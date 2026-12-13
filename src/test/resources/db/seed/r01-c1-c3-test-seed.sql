-- R01 synthetic C1-C3 seed for the isolated RoadmapSeedIT schema.
-- Workbook-derived Pipeline shape: T_30_01_07, draft statement at line 3403.
-- Use explicit mapped columns. Optional absent business values are left NULL.
-- Identity accounts and credentials are provisioned by the test in memory.

-- C1 Foundation: authoritative companies and product reference.
INSERT INTO T_10_02_01 (F_00, F_01, F_04, F_08) VALUES (101, 'COMPANY', 'Company', TRUE);
INSERT INTO T_10_02_06 (F_00, F_01, F_04) VALUES (101, 'ACTIVE', 'Active');
INSERT INTO T_10_02_11 (F_00, F_01, F_04, F_05, F_07, F_09) VALUES
    (101, 'R01_ALPHA', 'Synthetic Alpha', '2020-01-01', 101, 101),
    (102, 'R01_BETA', 'Synthetic Beta', '2020-01-01', 101, 101);
INSERT INTO T_10_03_09 (F_00, F_01, F_04, F_10)
VALUES (101, 'R01_TEST_GAS', 'Synthetic gas product', TRUE);

-- C3 Engineering: catalogs and parent rows before facilities, pipelines and segments.
INSERT INTO T_30_01_01 (F_00, F_01, F_04, F_05) VALUES (101, 'TRANSPORT', 'Transport system', TRUE);
INSERT INTO T_30_01_02 (F_00, F_01, F_04, F_05) VALUES (101, 'GAS', 'Gas pipeline', TRUE);
INSERT INTO T_30_01_03 (F_00, F_01, F_04, F_05) VALUES (101, 'IN_SERVICE', 'In service', TRUE);
INSERT INTO T_30_02_01 (F_00, F_01, F_04, F_05, A_01) VALUES (101, 'STATION', 'Station', TRUE, 0);
INSERT INTO T_30_02_03 (F_00, F_01, F_04, F_05) VALUES (101, 'IN_SERVICE', 'In service', TRUE);
INSERT INTO T_30_01_06 (F_00, F_01, F_04, F_07, F_08, F_09, F_10, A_01) VALUES
    (101, 'R01_ALPHA_SYSTEM', 'Synthetic Alpha system', 101, 101, 101, 101, 0),
    (102, 'R01_BETA_SYSTEM', 'Synthetic Beta system', 101, 102, 101, 101, 0);
INSERT INTO T_30_02_04 (F_00, F_01, F_02, F_09, F_12, F_13, A_01) VALUES
    (101, 'R01_ALPHA_STATION', 'Synthetic Alpha station', 101, 101, 101, 0),
    (102, 'R01_BETA_STATION', 'Synthetic Beta station', 102, 101, 101, 0);
INSERT INTO T_30_01_13 (F_00, F_01, F_02) VALUES (101, 101, 101), (102, 102, 102);
INSERT INTO T_30_01_07 (F_00, F_01, F_02, F_03, F_05, F_18, F_19, F_21, F_22, F_23) VALUES
    (101, 'R01_ALPHA_PIPE', 'Synthetic Alpha pipeline', 'DN 500', 10, 101, 101, 101, 101, 101),
    (102, 'R01_BETA_PIPE', 'Synthetic Beta pipeline', 'DN 600', 12, 102, 102, 102, 101, 101);
INSERT INTO T_30_01_08 (F_00, F_01, F_02, F_03, F_04, F_05, F_07, F_08, F_20, F_21) VALUES
    (101, 'R01_ALPHA_SEGMENT', 'Synthetic Alpha segment', 508, 10, 10, 0, 10, 101, 101),
    (102, 'R01_BETA_SEGMENT', 'Synthetic Beta segment', 610, 12, 12, 0, 12, 102, 101);

-- C2 Coordination: audit records refer logically to the seeded engineering entities.
INSERT INTO T_20_02_01 (F_00, F_01, F_02, F_04, F_05, F_06, F_07, F_08, F_09) VALUES
    (101, 'TOPOLOGY', 'SEED', 'TOPOLOGY', 'PIPELINE', 101, 'SUCCESS', '2020-01-01 00:00:00', 'r01-seed-alpha'),
    (102, 'TOPOLOGY', 'SEED', 'TOPOLOGY', 'PIPELINE', 102, 'SUCCESS', '2020-01-01 00:00:00', 'r01-seed-beta');

-- Synthetic omission probes (fixture source keys, not workbook records):
-- T_30_01_07 / R01_WITHHELD_PIPE (F_00=199): withheld because F_18=199
-- has no owning T_10_02_11 row. This owner reference is logical.
-- T_30_01_08 / R01_WITHHELD_SEGMENT: withheld because its parent pipeline
-- T_30_01_07.F_00=199 was excluded. The physical FK is T_30_01_08_FK_01.
