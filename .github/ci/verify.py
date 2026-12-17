"""Route HyFloAPI verification and account for every Failsafe test case."""

import argparse
from collections import Counter
import json
import os
from pathlib import Path, PurePosixPath
import re
import subprocess
from urllib.parse import unquote, urlsplit
import xml.etree.ElementTree as ET


SHARD_MANIFEST = Path(".github/ci/integration-shards.json")
SHARDS = ("A", "B", "C", "D", "E", "F", "G")
SHA = re.compile(r"[0-9a-f]{40}")
TEST_METHOD = re.compile(r"^[ \t]*@Test[ \t]*\n(?:[ \t]*@[^\n]+\n)*[ \t]*(?:public\s+)?void\s+(\w+)\s*\(", re.MULTILINE)
LINK = re.compile(
    r'!?\[[^\]\n]+\]\(\s*(<[^>\n]+>|[^\s)]+)(?:\s+["\'][^\n]*?["\'])?\s*\)'
    r'|^\s*\[[^\]\n]+\]:\s*(<[^>\n]+>|\S+)',
    re.MULTILINE,
)


def git(*args):
    return subprocess.check_output(["git", *args], stderr=subprocess.DEVNULL)


def changed_docs(event, before, head):
    """Return changed Markdown paths, or None when full verification is required."""
    if event != "push" or not SHA.fullmatch(before) or not SHA.fullmatch(head) or before == "0" * 40:
        return None
    try:
        git("merge-base", "--is-ancestor", before, head)
        fields = git("diff", "--name-status", "--no-renames", "-z", before, head, "--").decode().split("\0")
        if fields.pop() or not fields or len(fields) % 2:
            return None
        files = []
        for status, name in zip(fields[::2], fields[1::2]):
            path = PurePosixPath(name)
            if not (path == PurePosixPath("README.md") or
                    (path.parts[0] == "docs" and path.suffix == ".md")):
                return None
            if status not in {"A", "M", "D"}:
                return None
            for tree in ({before, head} if status == "M" else {before if status == "D" else head}):
                entry = git("--literal-pathspecs", "ls-tree", "-z", tree, "--", name)
                if not entry.startswith((b"100644 blob ", b"100755 blob ")) or entry.count(b"\0") != 1:
                    return None
            if status != "D":
                files.append(name)
        return files
    except (subprocess.CalledProcessError, UnicodeError):
        return None


def route(event, before, head):
    docs = changed_docs(event, before, head)
    lane = "full" if docs is None else "docs"
    with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as output:
        print(f"lane={lane}", file=output)
        print(f"docs={json.dumps(docs or [], ensure_ascii=True)}", file=output)
    print(f"Verification lane: {lane}")


def markdown_prose(text):
    # Exclude fenced examples from relative-link validation.
    fence = None
    for line in text.splitlines():
        match = re.match(r"^ {0,3}(`{3,}|~{3,})(.*)$", line)
        if match:
            mark, tail = match.groups()
            if fence is None:
                fence = mark
                continue
            if mark[0] == fence[0] and len(mark) >= len(fence) and not tail.strip():
                fence = None
                continue
        if fence is None:
            yield line
    if fence:
        raise ValueError("Unclosed Markdown code fence")


def check_docs(files):
    root = Path.cwd()
    errors = []
    for name in files:
        source = Path(name)
        text = source.read_text(encoding="utf-8")
        if "\0" in text:
            errors.append(f"{name}: unexpected NUL in Markdown")
            continue
        prose = "\n".join(markdown_prose(text))
        checked = set()
        for inline, reference in LINK.findall(prose):
            target = (inline or reference).strip("<>")
            if target in checked:
                continue
            checked.add(target)
            url = urlsplit(target)
            if url.scheme or url.netloc or not url.path or url.path.startswith("/"):
                continue
            resolved = (source.parent / unquote(url.path)).resolve()
            if not resolved.is_relative_to(root) or not resolved.exists():
                errors.append(f"{name}: invalid relative link {target}")
        print(f"Checked Markdown: {name}")
    require(not errors, "\n".join(errors))
    print(f"Documentation verification passed ({len(files)} existing files)")


def require(condition, message):
    if not condition:
        raise ValueError(message)


def discover_integration_cases():
    tests = {}
    java_root = Path("src/test/java")
    for path in sorted(java_root.rglob("*.java")):
        name = path.stem
        if not (name.startswith("IT") or name.endswith(("IT", "ITCase"))):
            continue
        class_name = ".".join(path.relative_to(java_root).with_suffix("").parts)
        text = path.read_text(encoding="utf-8")
        require(re.search(rf"\bclass\s+{re.escape(name)}\b", text), f"{path}: unsupported integration class")
        require(not re.search(r"@(Nested|RepeatedTest|TestFactory|TestTemplate|ParameterizedTest|ParameterizedClass)\b", text),
                f"{path}: extend CI case discovery for this JUnit test shape")
        methods = TEST_METHOD.findall(text)
        require(methods and len(methods) == len(set(methods)) == len(re.findall(r"@Test\b", text)),
                f"{path}: integration inventory could not account for every @Test")
        require(name not in tests, f"Duplicate integration class selector: {name}")
        tests[name] = (class_name, methods)
    return tests


def plan():
    manifest = json.loads(SHARD_MANIFEST.read_text(encoding="utf-8"))
    tests = discover_integration_cases()
    require(set(manifest["shards"]) == set(SHARDS), "Expected seven named integration shards")
    actual = {name: sorted(methods) for name, (_, methods) in tests.items()}
    expected = {name: sorted(methods) for name, methods in manifest["cases"].items()}
    require(expected == actual, "Integration source inventory differs from the manifest; review selectors and cases")

    assigned = Counter()
    selectors = {}
    cases = {}
    for key in SHARDS:
        shard = manifest["shards"][key]
        require(set(shard) == {"classes", "methods"}, f"Shard {key}: invalid selector fields")
        classes = shard["classes"]
        method_groups = shard["methods"]
        require(isinstance(classes, list) and isinstance(method_groups, dict), f"Shard {key}: invalid selector shape")
        require(all(name in tests for name in classes), f"Shard {key}: unknown integration class")
        require(not set(classes) & set(method_groups), f"Shard {key}: class and method selectors overlap")
        identities = Counter((tests[name][0], method) for name in classes for method in actual[name])
        parts = list(classes)
        for name, methods in method_groups.items():
            require(name in tests, f"Shard {key}: unknown method-selector class {name}")
            require(isinstance(methods, list) and methods, f"Shard {key}: empty or invalid method group for {name}")
            require(set(methods) <= set(actual[name]), f"Shard {key}: unknown method for {name}")
            identities.update((tests[name][0], method) for method in methods)
            parts.append(f"{name}#{'+'.join(methods)}")
        require(identities, f"Shard {key}: empty integration shard")
        assigned.update(identities)
        cases[key] = identities
        selectors[key] = ",".join(parts)
    all_cases = Counter((qualified, method) for qualified, methods in tests.values() for method in methods)
    require(assigned == all_cases,
            f"Invalid integration partition. Missing: {all_cases - assigned}. Excess: {assigned - all_cases}")
    return selectors, cases


def report_cases(directory):
    reports = sorted(directory.glob("TEST-*.xml"))
    require(reports, f"{directory}: missing test reports")
    cases = Counter()
    for report in reports:
        suite = ET.parse(report).getroot()
        entries = suite.findall("testcase")
        require(int(suite.get("tests", "0")) == len(entries) and entries, f"{report}: inconsistent or empty report")
        require(not any(int(suite.get(key, "0")) for key in ("failures", "errors", "skipped")),
                f"{report}: test suite failed or skipped a case")
        for case in entries:
            require(not any(case.find(tag) is not None
                            for tag in ("failure", "error", "skipped", "flakyFailure", "flakyError", "rerunFailure", "rerunError")),
                    f"{report}: test case failed, retried or skipped")
            cases[case.attrib["classname"], case.attrib["name"]] += 1
    require(all(count == 1 for count in cases.values()), f"{directory}: duplicate test cases")
    return cases


def verify_reports(sha, artifacts):
    _, expected = plan()
    unit = report_cases(Path("target/surefire-reports"))
    print(f"Unit coverage: {len(unit)} passing test cases")
    for key in SHARDS:
        folder = artifacts / f"integration-{sha}-{key}" / "failsafe-reports"
        actual = report_cases(folder)
        summary = ET.parse(folder / "failsafe-summary.xml").getroot()
        require(int(summary.findtext("completed", "0")) == len(actual)
                and not any(int(summary.findtext(k, "0")) for k in ("errors", "failures", "skipped", "flakes")),
                f"Shard {key}: inconsistent Failsafe summary")
        require(actual == expected[key],
                f"Shard {key}: missing {expected[key] - actual}; excess {actual - expected[key]}")
        print(f"MySQL shard {key}: {len(actual)} passing test cases")
    print(f"MySQL coverage: {sum(len(cases) for cases in expected.values())} integration cases run exactly once")


def main():
    parser = argparse.ArgumentParser()
    sub = parser.add_subparsers(dest="command", required=True)
    routing = sub.add_parser("route")
    routing.add_argument("event")
    routing.add_argument("before")
    routing.add_argument("head")
    docs = sub.add_parser("docs")
    docs.add_argument("paths")
    select = sub.add_parser("select")
    select.add_argument("shard", choices=SHARDS)
    reports = sub.add_parser("reports")
    reports.add_argument("sha")
    reports.add_argument("artifacts", type=Path)
    sub.add_parser("inventory")
    args = parser.parse_args()
    if args.command == "route":
        route(args.event, args.before, args.head)
    elif args.command == "docs":
        check_docs(json.loads(args.paths))
    elif args.command == "select":
        print(plan()[0][args.shard])
    elif args.command == "reports":
        verify_reports(args.sha, args.artifacts)
    else:
        print(json.dumps({name: methods for name, (_, methods) in discover_integration_cases().items()}, indent=2))


if __name__ == "__main__":
    try:
        main()
    except (ValueError, OSError, ET.ParseError) as failure:
        raise SystemExit(str(failure)) from failure
