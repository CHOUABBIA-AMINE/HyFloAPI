# DM-REV-03 field-level reference matrix

Source baseline [`8c50c6822bfe331f45db37f63cd7c2eb771fdd3d`](https://github.com/CHOUABBIA-AMINE/HyFloAPI/commit/8c50c6822bfe331f45db37f63cd7c2eb771fdd3d), tree `a90cfd430af5535c131b765271209bf808627bb8`. The implementation allowlist, exact acceptance cases and task status are in [the roadmap](ROADMAP.md#dm-rev-03-implementation-envelope--2026-11-29).

Scope includes scalar identity fields across C1–C6, including embedded fields, and their trace/opaque identifiers and relevant source/target discriminators. Primary keys, optimistic-lock fields, counters, same-owner JPA joins and credential secrets/digests are outside the matrix. Every named target refers to its owning module and physical primary-key column. A named candidate target on a deferred row describes the model's intended reference and does not assert a checked relationship. Entity names and fields locate source mappings under `src/main/java/dz/sh/hyflo/modules/<set>/<declaring-owner>/domain/model/`.

`N` = required column, `Y` = nullable, `I` = JPA non-updatable and `M` = JPA updatable. Box changes only the persistent field type. Rows without a change retain their Java and physical mapping.

| Code | Physical relation, retention and write admission |
|---|---|
| K | Existing named restrictive scalar FK. Preserve nullability, target, name and restrictive update/deletion. Eligibility stays with the applicable owner. |
| S | Add the named restrictive scalar FK. Retain the referenced AnalyticsRun while cited. Planning admission resolves the exact succeeded run and its pinned definition and dataset versions through Analytics. |
| C | Organization validates COMPANY kind in the existing Identity application boundary. No new FK or deletion rule. Permission and current eligibility remain distinct. |
| D | Stable candidate target. Preserve scalar storage. No FK or database deletion rule is added. The declaring and target owners must agree on retention/deletion and eligibility before a later FK rollout. |
| P | Polymorphic discriminator plus ID, and revision where specified. No single physical FK or blanket deletion rule. For recognized Engineering kinds on new Planning registration, validate through the exact owner and exact class. Other polymorphic admission remains with the declaring workflow and must resolve by kind and exact ID, applying scope and revision membership where required. Historical values are retained. |
| E | Evidence/revision reference. Preserve exact identity. Use the referenced owner to verify evidence, revision and eligibility in the appropriate selected use case. No new FK/cascade and no permission to purge history. |
| H | Immutable Identity snapshot. Preserve the originally recorded value independently of later target changes. No new FK/cascade or live re-resolution on reads. |
| A | Actor attribution or assignment. Derive live actors through the authorized action and preserve historical attribution. An untyped actor scalar has no verified single-table FK or deletion rule. |
| T | Opaque correlation with recorded byte sequence and baseline field limit. No target lookup, rewrite or cascade. Future cross-circle contracts may cap new correlation keys at 160 subject to channel compatibility. |
| O | Opaque key, discriminator, external locator or fingerprint. Preserve meaning and retention with the declaring owner. No FK or target deletion rule is implied. |
| U | Owner or target contract unverified. Retain the scalar and defer physical and admission changes until ownership is decided. |

The exact-SHA inventory covers 332 scalar numeric reference declarations (including the two-table embedded mapping once), 22 correlation declarations and 72 related opaque keys, discriminators or evidence fields. This includes all 13 primitive reference declarations.

| Declaring owner | Java field | Physical mapping | Baseline type | Nullable/write | Target or discriminator | Disposition |
|---|---|---|---|---|---|---|
| identity | AuthorizationScope.scopeType | T_10_01_15.F_05 / T_10_01_16.F_05 | String(16) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| identity | AuthorizationScope.organizationUnitId | T_10_01_15.F_06 / T_10_01_16.F_06 | long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | C / Box |
| identity | AuthorizationScope.scopeReferenceId | T_10_01_15.F_07 / T_10_01_16.F_07 | Long | Y/I | scopeType: GLOBAL => null; PIPELINE => Topology.Pipeline; REGION/INFRASTRUCTURE => owner/type contract pending | P |
| infra | File.storageKey | T_10_00_01.F_01 | String(255) | N/I | Declaring owner evidence / external namespace | O |
| identity | User.employeeId | T_10_01_08.F_03 | Long | Y/M | organization.Employee T_10_02_09.F_00 | K, T_10_01_08_FK_04 |
| identity | User.profilePictureFileId | T_10_01_08.F_04 | Long | Y/M | infra.File T_10_00_01.F_00 | E |
| identity | User.owningOrganizationUnitId | T_10_01_08.F_05 | long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | C / Box |
| identity | AuthenticationEvent.correlationId | T_10_01_12.F_03 | String(100) | N/I | Declaring owner trace; opaque correlation | T |
| identity | UserLifecycleEvent.correlationId | T_10_01_18.F_03 | String(100) | N/I | Declaring owner trace; opaque correlation | T |
| identity | UserLifecycleEvent.owningOrganizationUnitId | T_10_01_18.F_07 | long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | H / Box |
| identity | UserEmployeeAssociationEvent.correlationId | T_10_01_19.F_03 | String(100) | N/I | Declaring owner trace; opaque correlation | T |
| identity | UserEmployeeAssociationEvent.owningOrganizationUnitId | T_10_01_19.F_05 | long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | H / Box |
| identity | UserEmployeeAssociationEvent.previousEmployeeId | T_10_01_19.F_06 | Long | Y/I | organization.Employee T_10_02_09.F_00 | H |
| identity | UserEmployeeAssociationEvent.resultingEmployeeId | T_10_01_19.F_07 | Long | Y/I | organization.Employee T_10_02_09.F_00 | H |
| identity | PlatformRoleGrant.correlationId | T_10_01_20.F_05 | String(36) | N/I | Declaring owner trace; opaque correlation | T |
| identity | PlatformRoleGrant.revocationCorrelationId | T_10_01_20.F_07 | String(36) | Y/M | Declaring owner trace; opaque correlation | T |
| identity | RoleDefinitionEvent.correlationId | T_10_01_21.F_03 | String(36) | N/I | Declaring owner trace; opaque correlation | T |
| identity | CapabilityReconciliationEvent.correlationId | T_10_01_22.F_02 | String(36) | N/I | Declaring owner trace; opaque correlation | T |
| identity | CapabilityReconciliationEvent.manifestId | T_10_01_22.F_04 | String(120) | N/I | Declaring owner evidence / external namespace | O |
| identity | CapabilityReconciliationEvent.manifestDigest | T_10_01_22.F_05 | String(64) | N/I | Content fingerprint; no target lookup | O |
| identity | GroupDefinitionEvent.correlationId | T_10_01_23.F_03 | String(36) | N/I | Declaring owner trace; opaque correlation | T |
| organization | Employee.birthLocalityId | T_10_02_09.F_15 | Long | Y/M | reference.Locality T_10_03_06.F_00 | D |
| organization | Employee.addressLocalityId | T_10_02_09.F_16 | Long | Y/M | reference.Locality T_10_03_06.F_00 | D |
| organization | Employee.nationalityCountryId | T_10_02_09.F_17 | Long | Y/M | reference.Country T_10_03_01.F_00 | D |
| organization | Employee.pictureFileId | T_10_02_09.F_18 | Long | Y/M | infra.File T_10_00_01.F_00 | E |
| configuration | Parameter.owningModule | T_20_01_01.F_02 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| configuration | ParameterValue.changedByActorId | T_20_01_02.F_06 | long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A / Box |
| configuration | FeatureFlag.owningModule | T_20_01_03.F_02 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| configuration | FeatureFlag.changedByActorId | T_20_01_03.F_06 | long | N/M | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A / Box |
| audit | AuditEvent.sourceModule | T_20_02_01.F_01 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| audit | AuditEvent.targetModule | T_20_02_01.F_04 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| audit | AuditEvent.targetType | T_20_02_01.F_05 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| audit | AuditEvent.targetId | T_20_02_01.F_06 | long | N/I | targetModule + targetType | P / Box |
| audit | AuditEvent.correlationId | T_20_02_01.F_09 | String(255) | N/I | Declaring owner trace; opaque correlation | T |
| audit | AuditEvent.actorId | T_20_02_01.F_10 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| audit | AuditAccessRecord.resourceReference | T_20_02_03.F_03 | String(255) | N/I | Declaring owner evidence / external namespace | O |
| audit | AuditAccessRecord.correlationId | T_20_02_03.F_05 | String(255) | N/I | Declaring owner trace; opaque correlation | T |
| audit | AuditAccessRecord.actorId | T_20_02_03.F_06 | long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A / Box |
| workflow | WorkflowTargetType.owningModule | T_20_03_01.F_02 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| workflow | WorkflowInstance.targetRevisionReference | T_20_03_06.F_01 | String(255) | N/I | Declaring owner evidence / external namespace | O |
| workflow | WorkflowInstance.targetId | T_20_03_06.F_04 | long | N/I | WorkflowDefinition.workflowTargetType.owningModule + code; targetRevisionReference | P / Box |
| workflow | WorkflowInstance.initiatedByActorId | T_20_03_06.F_05 | long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A / Box |
| workflow | WorkflowTask.assignedActorId | T_20_03_07.F_03 | Long | Y/M | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| workflow | WorkflowTask.assignedRoleId | T_20_03_07.F_04 | Long | Y/M | identity.Role T_10_01_04.F_00 | D |
| workflow | WorkflowStateHistory.correlationId | T_20_03_08.F_05 | String(255) | N/I | Declaring owner trace; opaque correlation | T |
| workflow | WorkflowStateHistory.decidedByActorId | T_20_03_08.F_06 | long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A / Box |
| notification | NotificationRequest.sourceModule | T_20_04_03.F_01 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| notification | NotificationRequest.sourceEventId | T_20_04_03.F_02 | String(255) | N/I | Opaque key in sourceModule namespace | O / Rename to sourceEventKey |
| notification | NotificationRequest.targetReference | T_20_04_03.F_03 | String(255) | Y/I | Opaque optional target hint | O |
| notification | NotificationMessage.recipientUserId | T_20_04_04.F_05 | long | N/I | identity.User T_10_01_08.F_00 | D / Box |
| integration | ExternalSystem.ownerOrganizationUnitId | T_20_05_01.F_06 | long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D / Box |
| integration | IntegrationJobRun.triggeredByActorId | T_20_05_02.F_06 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| integration | IntegrationExchangeMessage.externalMessageId | T_20_05_03.F_02 | String(255) | Y/I | Declaring owner evidence / external namespace | O |
| integration | IntegrationExchangeMessage.payloadReference | T_20_05_03.F_03 | String(255) | Y/I | Declaring owner evidence / external namespace | O |
| integration | IntegrationExchangeMessage.payloadHash | T_20_05_03.F_04 | String(64) | Y/I | Content fingerprint; no target lookup | O |
| integration | IntegrationExchangeMessage.correlationId | T_20_05_03.F_06 | String(255) | N/I | Declaring owner trace; opaque correlation | T |
| integration | IntegrationRejectedRecord.recordReference | T_20_05_04.F_01 | String(255) | N/I | Declaring owner evidence / external namespace | O |
| integration | IntegrationRejectedRecord.targetModule | T_20_05_04.F_02 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| topology | PipelineSystem.productId | T_30_01_06.F_07 | Long | Y/I | reference.Product T_10_03_09.F_00 | D |
| topology | PipelineSystem.ownerOrganizationUnitId | T_30_01_06.F_08 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| topology | Pipeline.ownerOrganizationUnitId | T_30_01_07.F_21 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| topology | Pipeline.managerOrganizationUnitId | T_30_01_07.F_22 | Long | Y/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| topology | Pipeline.productId | T_30_01_07.F_23 | Long | Y/I | reference.Product T_10_03_09.F_00 | D |
| topology | Pipeline.capacityUnitId | T_30_01_07.F_24 | Long | Y/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| topology | Pipeline.constructionMaterialId | T_30_01_07.F_25 | Long | Y/I | Catalog owner/identity unverified | U |
| topology | Pipeline.exteriorCoatingId | T_30_01_07.F_26 | Long | Y/I | Catalog owner/identity unverified | U |
| topology | Pipeline.interiorCoatingId | T_30_01_07.F_27 | Long | Y/I | Catalog owner/identity unverified | U |
| topology | Pipeline.departureFacilityId | T_30_01_07.F_28 | Long | Y/I | assets.Facility T_30_02_04.F_00 | D |
| topology | Pipeline.arrivalFacilityId | T_30_01_07.F_29 | Long | Y/I | assets.Facility T_30_02_04.F_00 | D |
| topology | PipelineSegment.ownerOrganizationUnitId | T_30_01_08.F_14 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| topology | PipelineSegment.constructionMaterialId | T_30_01_08.F_15 | Long | Y/I | Catalog owner/identity unverified | U |
| topology | PipelineSegment.exteriorCoatingId | T_30_01_08.F_16 | Long | Y/I | Catalog owner/identity unverified | U |
| topology | PipelineSegment.interiorCoatingId | T_30_01_08.F_17 | Long | Y/I | Catalog owner/identity unverified | U |
| topology | PipelineSegment.departureFacilityId | T_30_01_08.F_18 | Long | Y/I | assets.Facility T_30_02_04.F_00 | D |
| topology | PipelineSegment.arrivalFacilityId | T_30_01_08.F_19 | Long | Y/I | assets.Facility T_30_02_04.F_00 | D |
| topology | TopologyNode.locationId | T_30_01_10.F_03 | Long | Y/I | reference.Location T_10_03_07.F_00 | D |
| topology | TopologyNode.facilityId | T_30_01_10.F_04 | Long | Y/I | assets.Facility T_30_02_04.F_00 | D |
| topology | TopologyConnection.capacityUnitId | T_30_01_11.F_03 | Long | Y/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| topology | PipelineSupplier.contractReference | T_30_01_12.F_02 | String(160) | Y/I | Declaring owner evidence / external namespace | O |
| topology | PipelineSupplier.batchReference | T_30_01_12.F_03 | String(160) | Y/I | Declaring owner evidence / external namespace | O |
| topology | PipelineSupplier.partyId | T_30_01_12.F_04 | Long | N/I | party.Party T_30_03_04.F_00 | D |
| topology | PipelineSystemFacility.facilityId | T_30_01_13.F_01 | Long | N/I | assets.Facility T_30_02_04.F_00 | D |
| topology | TopologyRevision.contentHash | T_30_01_14.F_02 | String(64) | N/I | Content fingerprint; no target lookup | O |
| topology | TopologyRevision.snapshotFileId | T_30_01_14.F_04 | Long | N/I | infra.File T_10_00_01.F_00 | E |
| topology | TopologyRevision.workflowInstanceId | T_30_01_14.F_05 | Long | Y/I | workflow.WorkflowInstance T_20_03_06.F_00 | E |
| topology | TopologyRevision.publishedByActorId | T_30_01_14.F_06 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| assets | Facility.capacityUnitId | T_30_02_04.F_08 | Long | Y/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| assets | Facility.locationId | T_30_02_04.F_09 | Long | Y/I | reference.Location T_10_03_07.F_00 | D |
| assets | Facility.ownerOrganizationUnitId | T_30_02_04.F_10 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| assets | Facility.supplierPartyId | T_30_02_04.F_11 | Long | Y/I | party.Party T_30_03_04.F_00 | D |
| assets | Equipment.manufacturerPartyId | T_30_02_05.F_09 | Long | Y/I | party.Party T_30_03_04.F_00 | D |
| assets | Equipment.ownerOrganizationUnitId | T_30_02_05.F_10 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| assets | EquipmentModel.manufacturerPartyId | T_30_02_06.F_05 | Long | N/I | party.Party T_30_03_04.F_00 | D |
| assets | EquipmentInstallation.pipelineSegmentId | T_30_02_07.F_04 | Long | Y/I | topology.PipelineSegment T_30_01_08.F_00 | D |
| assets | EquipmentInstallation.installerPartyId | T_30_02_07.F_05 | Long | Y/I | party.Party T_30_03_04.F_00 | D |
| assets | EquipmentInstallation.evidenceFileId | T_30_02_07.F_06 | Long | Y/I | infra.File T_10_00_01.F_00 | E |
| assets | EquipmentAttributeDefinition.measurementDomainId | T_30_02_08.F_08 | Long | Y/I | reference.MeasurementDomain T_10_03_08.F_00 | D |
| assets | EquipmentAttributeValue.measurementUnitId | T_30_02_09.F_07 | Long | Y/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| assets | AssetLifecycleEvent.actorId | T_30_02_10.F_04 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| assets | MaintenanceWorkOrder.assignedOrganizationUnitId | T_30_02_11.F_07 | Long | Y/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| assets | MaintenanceWorkOrder.assignedActorId | T_30_02_11.F_08 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| assets | MaintenanceWorkOrder.workflowInstanceId | T_30_02_11.F_09 | Long | Y/I | workflow.WorkflowInstance T_20_03_06.F_00 | E |
| assets | FacilityProduct.productId | T_30_02_12.F_01 | Long | N/I | reference.Product T_10_03_09.F_00 | D |
| assets | FacilityParty.partyId | T_30_02_13.F_01 | Long | N/I | party.Party T_30_03_04.F_00 | D |
| assets | FacilityParty.partyRoleId | T_30_02_13.F_02 | Long | N/I | party.PartyRole T_30_03_03.F_00 | D |
| party | Party.taxIdentifier | T_30_03_04.F_06 | String(160) | Y/I | Declaring owner evidence / external namespace | O |
| party | Party.countryId | T_30_03_04.F_07 | Long | Y/I | reference.Country T_10_03_01.F_00 | D |
| party | PartyAddress.countryId | T_30_03_06.F_04 | Long | Y/I | reference.Country T_10_03_01.F_00 | D |
| party | PartyAddress.localityId | T_30_03_06.F_05 | Long | Y/I | reference.Locality T_10_03_06.F_00 | D |
| telemetry | DataSource.ownerOrganizationUnitId | T_40_01_02.F_09 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| telemetry | DataSource.externalSystemId | T_40_01_02.F_10 | Long | Y/I | integration.ExternalSystem T_20_05_01.F_00 | D |
| telemetry | TelemetryPoint.measurementUnitId | T_40_01_08.F_08 | Long | Y/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| telemetry | TelemetryPoint.measurementMetricId | T_40_01_08.F_09 | Long | N/I | reference.MeasurementMetric T_10_03_12.F_00 | K, T_40_01_08_FK_01 |
| telemetry | TelemetryPointBinding.targetTypeCode | T_40_01_09.F_01 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| telemetry | TelemetryPointBinding.targetId | T_40_01_09.F_04 | Long | N/I | targetTypeCode + topologyRevisionId where supplied | P |
| telemetry | TelemetryPointBinding.topologyRevisionId | T_40_01_09.F_05 | Long | Y/I | topology.TopologyRevision T_30_01_14.F_00 | E |
| telemetry | TelemetryIngestionBatch.correlationId | T_40_01_10.F_01 | String(160) | N/I | Declaring owner trace; opaque correlation | T |
| telemetry | TelemetryIngestionBatch.triggeredByActorId | T_40_01_10.F_09 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| telemetry | TelemetryReading.sourceSequenceNumber | T_40_01_11.F_07 | String(160) | Y/I | Declaring owner evidence / external namespace | O |
| telemetry | TelemetryReading.correlationId | T_40_01_11.F_08 | String(160) | N/I | Declaring owner trace; opaque correlation | T |
| telemetry | TelemetryReading.measurementUnitId | T_40_01_11.F_19 | Long | Y/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| telemetry | TelemetryReading.productId | T_40_01_11.F_20 | Long | Y/I | reference.Product T_10_03_09.F_00 | D |
| telemetry | TelemetryReading.recordedByActorId | T_40_01_11.F_21 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| telemetry | TelemetryReading.recordedByEmployeeId | T_40_01_11.F_22 | Long | Y/I | organization.Employee T_10_02_09.F_00 | D |
| telemetry | TelemetryReading.operationTypeId | T_40_01_11.F_23 | Long | Y/I | reference.OperationType T_10_03_11.F_00 | K, T_40_01_11_FK_01 |
| telemetry | TelemetryQualityAssessment.assessedByActorId | T_40_01_12.F_04 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| telemetry | TelemetryQualityAssessment.assessedByEmployeeId | T_40_01_12.F_05 | Long | Y/I | organization.Employee T_10_02_09.F_00 | D |
| telemetry | TelemetryQualityAssessment.workflowInstanceId | T_40_01_12.F_06 | Long | Y/I | workflow.WorkflowInstance T_20_03_06.F_00 | E |
| telemetry | TrustedTelemetryReading.measurementUnitId | T_40_01_13.F_09 | Long | Y/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| monitoring | MonitoringRule.targetTypeCode | T_40_02_03.F_05 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| monitoring | MonitoringRule.createdByActorId | T_40_02_03.F_08 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| monitoring | MonitoringRule.targetId | T_40_02_03.F_09 | Long | N/I | targetTypeCode | P |
| monitoring | MonitoringRule.telemetryPointId | T_40_02_03.F_10 | Long | Y/I | telemetry.TelemetryPoint T_40_01_08.F_00 | D |
| monitoring | MonitoringRule.measurementMetricId | T_40_02_03.F_11 | Long | Y/I | reference.MeasurementMetric T_10_03_12.F_00 | D |
| monitoring | MonitoringRule.ownerCompanyId | T_40_02_03.F_12 | Long | Y/I | organization.OrganizationUnit T_10_02_11.F_00; explicitly admitted COMPANY for R10 only, null for unpinned legacy | D |
| monitoring | MonitoringRule.telemetryPointBindingId | T_40_02_03.F_13 | Long | Y/I | telemetry.TelemetryPointBinding T_40_01_09.F_00; exact retained point/system binding, null for unpinned legacy | D |
| monitoring | MonitoringThreshold.measurementUnitId | T_40_02_04.F_11 | Long | N/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| monitoring | MonitoringEvaluation.correlationId | T_40_02_05.F_08 | String(160) | N/I | Declaring owner trace; opaque correlation | T |
| monitoring | MonitoringEvaluation.measurementUnitId | T_40_02_05.F_09 | Long | N/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| monitoring | MonitoringEvaluation.trustedTelemetryReadingId | T_40_02_05.F_10 | Long | N/I | telemetry.TrustedTelemetryReading T_40_01_13.F_00 | E |
| monitoring | MonitoringEvaluation.planRevisionId | T_40_02_05.F_11 | Long | Y/I | planning.PlanRevision T_40_03_04.F_00 | E |
| monitoring | PlanActualDeviation.measurementUnitId | T_40_02_06.F_08 | Long | N/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| monitoring | PlanActualDeviation.planTargetId | T_40_02_06.F_09 | Long | Y/I | planning.PlanTarget T_40_03_05.F_00 | D |
| monitoring | PlanActualDeviation.trustedTelemetryReadingId | T_40_02_06.F_10 | Long | N/I | telemetry.TrustedTelemetryReading T_40_01_13.F_00 | E |
| monitoring | OperationalState.targetTypeCode | T_40_02_07.F_02 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| monitoring | OperationalState.targetId | T_40_02_07.F_03 | Long | N/I | targetTypeCode | P |
| monitoring | OperationalState.telemetryPointId | T_40_02_07.F_04 | Long | Y/I | telemetry.TelemetryPoint T_40_01_08.F_00 | D |
| planning | PlanningPeriod.ownerOrganizationUnitId | T_40_03_02.F_08 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| planning | OperationalPlan.targetTypeCode | T_40_03_03.F_05 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| planning | OperationalPlan.productId | T_40_03_03.F_07 | Long | Y/I | reference.Product T_10_03_09.F_00 | D |
| planning | OperationalPlan.targetId | T_40_03_03.F_08 | Long | N/I | targetTypeCode | P |
| planning | OperationalPlan.ownerOrganizationUnitId | T_40_03_03.F_09 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| planning | OperationalPlan.createdByActorId | T_40_03_03.F_10 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| planning | PlanRevision.createdByActorId | T_40_03_04.F_08 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| planning | PlanRevision.submittedByActorId | T_40_03_04.F_09 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| planning | PlanRevision.approvedByActorId | T_40_03_04.F_10 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| planning | PlanRevision.workflowInstanceId | T_40_03_04.F_11 | Long | Y/I | workflow.WorkflowInstance T_20_03_06.F_00 | E |
| planning | PlanTarget.targetTypeCode | T_40_03_05.F_01 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| planning | PlanTarget.targetId | T_40_03_05.F_12 | Long | N/I | targetTypeCode | P |
| planning | PlanTarget.telemetryPointId | T_40_03_05.F_13 | Long | Y/I | telemetry.TelemetryPoint T_40_01_08.F_00 | D |
| planning | PlanTarget.measurementUnitId | T_40_03_05.F_14 | Long | N/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| planning | PlanTarget.measurementMetricId | T_40_03_05.F_15 | Long | Y/I | reference.MeasurementMetric T_10_03_12.F_00 | D |
| planning | PlanConstraint.targetTypeCode | T_40_03_06.F_02 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| planning | PlanConstraint.targetId | T_40_03_06.F_09 | Long | N/I | targetTypeCode | P |
| planning | PlanConstraint.measurementUnitId | T_40_03_06.F_10 | Long | Y/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| planning | Nomination.sourceTypeCode | T_40_03_07.F_07 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| planning | Nomination.destinationTypeCode | T_40_03_07.F_08 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| planning | Nomination.productId | T_40_03_07.F_11 | Long | N/I | reference.Product T_10_03_09.F_00 | D |
| planning | Nomination.quantityUnitId | T_40_03_07.F_12 | Long | N/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| planning | Nomination.rateUnitId | T_40_03_07.F_13 | Long | Y/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| planning | Nomination.sourceId | T_40_03_07.F_14 | Long | N/I | sourceTypeCode | P |
| planning | Nomination.destinationId | T_40_03_07.F_15 | Long | N/I | destinationTypeCode | P |
| planning | Nomination.shipperPartyId | T_40_03_07.F_16 | Long | N/I | party.Party T_30_03_04.F_00 | D |
| planning | Nomination.counterpartyId | T_40_03_07.F_17 | Long | Y/I | party.Party T_30_03_04.F_00 | D |
| planning | ForecastSeries.targetTypeCode | T_40_03_08.F_02 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| planning | ForecastSeries.targetId | T_40_03_08.F_05 | Long | N/I | targetTypeCode | P |
| planning | ForecastSeries.productId | T_40_03_08.F_06 | Long | Y/I | reference.Product T_10_03_09.F_00 | D |
| planning | ForecastSeries.operationTypeId | T_40_03_08.F_07 | Long | Y/I | reference.OperationType T_10_03_11.F_00 | D |
| planning | ForecastSeries.supervisorEmployeeId | T_40_03_08.F_08 | Long | Y/I | organization.Employee T_10_02_09.F_00 | D |
| planning | ForecastSeries.analyticsResultId | T_40_03_08.F_09 | Long | Y/I | Baseline unqualified; proposed Analytics.AnalyticsRun T_60_01_06.F_00 | S, add T_40_03_08_FK_02 / Rename to analyticsRunId |
| planning | ForecastPoint.measurementUnitId | T_40_03_09.F_10 | Long | N/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| planning | ForecastPoint.trustedTelemetryReadingId | T_40_03_09.F_11 | Long | Y/I | telemetry.TrustedTelemetryReading T_40_01_13.F_00 | E |
| planning | ForecastPoint.adjustedByActorId | T_40_03_09.F_12 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| custody | CustodyTransferPoint.targetTypeCode | T_40_04_03.F_05 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| custody | CustodyTransferPoint.targetId | T_40_04_03.F_08 | Long | N/I | targetTypeCode | P |
| custody | CustodyTransferPoint.productId | T_40_04_03.F_09 | Long | N/I | reference.Product T_10_03_09.F_00 | D |
| custody | CustodyTransferPoint.ownerOrganizationUnitId | T_40_04_03.F_10 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| custody | CustodyAgreement.documentVersionId | T_40_04_04.F_06 | Long | Y/I | documents.DocumentVersion T_40_05_05.F_00 | E |
| custody | CustodyAgreement.createdByActorId | T_40_04_04.F_07 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| custody | CustodyAgreementParty.partyId | T_40_04_05.F_03 | Long | N/I | party.Party T_30_03_04.F_00 | D |
| custody | CustodyAgreementParty.partyRoleId | T_40_04_05.F_04 | Long | N/I | party.PartyRole T_30_03_03.F_00 | D |
| custody | CustodyMeteringSystem.equipmentId | T_40_04_06.F_05 | Long | N/I | assets.Equipment T_30_02_05.F_00 | D |
| custody | CustodyMeteringSystem.calibrationDocumentVersionId | T_40_04_06.F_06 | Long | Y/I | documents.DocumentVersion T_40_05_05.F_00 | E |
| custody | CustodyMeasurementPeriod.lockedByActorId | T_40_04_07.F_06 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| custody | CustodyMeasurementPeriod.approvedByActorId | T_40_04_07.F_07 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| custody | CustodyMeasurementPeriod.workflowInstanceId | T_40_04_07.F_08 | Long | Y/I | workflow.WorkflowInstance T_20_03_06.F_00 | E |
| custody | CustodyMeasurementSnapshot.observedUnitId | T_40_04_08.F_11 | Long | N/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| custody | CustodyMeasurementSnapshot.correctedUnitId | T_40_04_08.F_12 | Long | Y/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| custody | CustodyMeasurementSnapshot.trustedTelemetryReadingId | T_40_04_08.F_13 | Long | N/I | telemetry.TrustedTelemetryReading T_40_01_13.F_00 | E |
| custody | CustodyMeasurementSnapshot.measurementMetricId | T_40_04_08.F_14 | Long | Y/I | reference.MeasurementMetric T_10_03_12.F_00 | D |
| custody | CustodyQuantityCalculation.evidenceFileId | T_40_04_09.F_09 | Long | Y/I | infra.File T_10_00_01.F_00 | E |
| custody | CustodyQuantityCalculation.observedUnitId | T_40_04_09.F_10 | Long | N/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| custody | CustodyQuantityCalculation.correctedUnitId | T_40_04_09.F_11 | Long | Y/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| custody | CustodyQuantityCalculation.calculatedByActorId | T_40_04_09.F_12 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| custody | CustodyTransferTicket.issuedByActorId | T_40_04_10.F_04 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| custody | CustodyTransferTicket.approvedByActorId | T_40_04_10.F_05 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| custody | CustodyTransferTicket.workflowInstanceId | T_40_04_10.F_06 | Long | Y/I | workflow.WorkflowInstance T_20_03_06.F_00 | E |
| custody | CustodyTicketLine.productId | T_40_04_11.F_06 | Long | N/I | reference.Product T_10_03_09.F_00 | D |
| custody | CustodyTicketLine.measurementUnitId | T_40_04_11.F_07 | Long | N/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| custody | CustodyReconciliation.measurementUnitId | T_40_04_12.F_08 | Long | N/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| custody | CustodyReconciliation.reconciledByActorId | T_40_04_12.F_09 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| custody | CustodyReconciliation.approvedByActorId | T_40_04_12.F_10 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| custody | CustodyReconciliation.workflowInstanceId | T_40_04_12.F_11 | Long | Y/I | workflow.WorkflowInstance T_20_03_06.F_00 | E |
| custody | CustodyDiscrepancy.measurementUnitId | T_40_04_13.F_08 | Long | N/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| custody | CustodyDiscrepancy.assignedActorId | T_40_04_13.F_09 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| custody | CustodyDiscrepancy.resolvedByActorId | T_40_04_13.F_10 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| custody | CustodyQualitySample.measurementUnitId | T_40_04_14.F_05 | Long | N/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| custody | CustodyQualitySample.certificateDocumentVersionId | T_40_04_14.F_06 | Long | Y/I | documents.DocumentVersion T_40_05_05.F_00 | E |
| custody | CustodyQualitySample.sampledByActorId | T_40_04_14.F_07 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| custody | CustodyQualitySample.measurementMetricId | T_40_04_14.F_08 | Long | Y/I | reference.MeasurementMetric T_10_03_12.F_00 | D |
| documents | Document.ownerTargetTypeCode | T_40_05_04.F_06 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| documents | Document.ownerTargetId | T_40_05_04.F_09 | Long | N/I | ownerTargetTypeCode | P |
| documents | Document.ownerOrganizationUnitId | T_40_05_04.F_10 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| documents | Document.createdByActorId | T_40_05_04.F_11 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| documents | DocumentVersion.contentHash | T_40_05_05.F_11 | String(64) | N/I | Content fingerprint; no target lookup | O |
| documents | DocumentVersion.fileId | T_40_05_05.F_12 | Long | N/I | infra.File T_10_00_01.F_00 | E |
| documents | DocumentVersion.languageId | T_40_05_05.F_13 | Long | Y/I | reference.Language T_10_03_02.F_00 | D |
| documents | DocumentVersion.uploadedByActorId | T_40_05_05.F_14 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| documents | DocumentVersion.approvedByActorId | T_40_05_05.F_15 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| documents | DocumentVersion.workflowInstanceId | T_40_05_05.F_16 | Long | Y/I | workflow.WorkflowInstance T_20_03_06.F_00 | E |
| documents | DocumentTargetLink.targetModule | T_40_05_06.F_01 | String(160) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| documents | DocumentTargetLink.targetTypeCode | T_40_05_06.F_02 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| documents | DocumentTargetLink.targetId | T_40_05_06.F_07 | Long | N/I | targetTypeCode + targetModule | P |
| documents | DocumentTargetLink.linkedByActorId | T_40_05_06.F_08 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| reporting | ReportDefinition.ownerOrganizationUnitId | T_40_06_02.F_08 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| reporting | ReportDefinitionRevision.contentHash | T_40_06_03.F_02 | String(64) | N/I | Content fingerprint; no target lookup | O |
| reporting | ReportDefinitionRevision.templateFileId | T_40_06_03.F_08 | Long | N/I | infra.File T_10_00_01.F_00 | E |
| reporting | ReportDefinitionRevision.createdByActorId | T_40_06_03.F_09 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| reporting | ReportRequest.correlationId | T_40_06_05.F_02 | String(160) | N/I | Declaring owner trace; opaque correlation | T |
| reporting | ReportRequest.requestedByActorId | T_40_06_05.F_04 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| reporting | ReportRequest.organizationUnitId | T_40_06_05.F_05 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| reporting | ReportRequest.workflowInstanceId | T_40_06_05.F_06 | Long | Y/I | workflow.WorkflowInstance T_20_03_06.F_00 | E |
| reporting | ReportInputSnapshot.sourceModule | T_40_06_08.F_01 | String(160) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| reporting | ReportInputSnapshot.sourceTypeCode | T_40_06_08.F_02 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| reporting | ReportInputSnapshot.sourceRevision | T_40_06_08.F_03 | String(160) | Y/I | Declaring owner evidence / external namespace | O |
| reporting | ReportInputSnapshot.contentHash | T_40_06_08.F_04 | String(64) | N/I | Content fingerprint; no target lookup | O |
| reporting | ReportInputSnapshot.sourceId | T_40_06_08.F_06 | Long | N/I | sourceModule + sourceTypeCode + sourceRevision | P |
| reporting | ReportInputSnapshot.evidenceFileId | T_40_06_08.F_07 | Long | Y/I | infra.File T_10_00_01.F_00 | E |
| reporting | ReportOutputArtifact.contentHash | T_40_06_09.F_03 | String(64) | N/I | Content fingerprint; no target lookup | O |
| reporting | ReportOutputArtifact.fileId | T_40_06_09.F_06 | Long | N/I | infra.File T_10_00_01.F_00 | E |
| reporting | ReportOutputArtifact.documentVersionId | T_40_06_09.F_07 | Long | Y/I | documents.DocumentVersion T_40_05_05.F_00 | E |
| alarm | Alarm.sourceKind | T_50_01_02.F_04 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| alarm | Alarm.correlationId | T_50_01_02.F_08 | String(160) | N/I | Declaring owner trace; opaque correlation | T |
| alarm | Alarm.ownerOrganizationUnitId | T_50_01_02.F_09 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| alarm | Alarm.monitoringAlertCandidateId | T_50_01_02.F_10 | Long | Y/I | monitoring.MonitoringAlertCandidate T_40_02_08.F_00 | D |
| alarm | Alarm.leakCandidateId | T_50_01_02.F_11 | Long | Y/I | leakdetection.LeakCandidate T_50_04_02.F_00 | D |
| alarm | Alarm.topologyRevisionId | T_50_01_02.F_12 | Long | Y/I | topology.TopologyRevision T_30_01_14.F_00 | E |
| alarm | Alarm.subjectTypeCode | T_50_01_02.F_13 | String(64) | Y/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| alarm | Alarm.subjectId | T_50_01_02.F_14 | Long | Y/I | Engineering kind from subjectTypeCode + topologyRevisionId where required | P |
| alarm | AlarmLifecycleEvent.actorId | T_50_01_03.F_05 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| alarm | AlarmRestriction.actorId | T_50_01_04.F_06 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| alarm | AlarmRestriction.workflowInstanceId | T_50_01_04.F_07 | Long | N/I | workflow.WorkflowInstance T_20_03_06.F_00 | E |
| alarm | AlarmClosure.closedByActorId | T_50_01_05.F_04 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| alarm | AlarmClosure.workflowInstanceId | T_50_01_05.F_05 | Long | N/I | workflow.WorkflowInstance T_20_03_06.F_00 | E |
| incident | Incident.sourceKind | T_50_02_02.F_04 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| incident | Incident.correlationId | T_50_02_02.F_10 | String(160) | N/I | Declaring owner trace; opaque correlation | T |
| incident | Incident.reportedByActorId | T_50_02_02.F_11 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| incident | Incident.reportedByEmployeeId | T_50_02_02.F_12 | Long | Y/I | organization.Employee T_10_02_09.F_00 | D |
| incident | Incident.responsibleOrganizationUnitId | T_50_02_02.F_13 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| incident | Incident.subjectTypeCode | T_50_02_02.F_14 | String(64) | Y/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| incident | Incident.subjectId | T_50_02_02.F_15 | Long | Y/I | Engineering kind from subjectTypeCode + topologyRevisionId where required | P |
| incident | Incident.topologyRevisionId | T_50_02_02.F_16 | Long | Y/I | topology.TopologyRevision T_30_01_14.F_00 | E |
| incident | Incident.alarmId | T_50_02_02.F_17 | Long | Y/I | alarm.Alarm T_50_01_02.F_00 | D |
| incident | Incident.trustedTelemetryReadingId | T_50_02_02.F_18 | Long | Y/I | telemetry.TrustedTelemetryReading T_40_01_13.F_00 | E |
| incident | IncidentLink.linkedByActorId | T_50_02_03.F_03 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| incident | IncidentImpact.affectedTargetTypeCode | T_50_02_04.F_01 | String(64) | Y/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| incident | IncidentImpact.affectedTargetId | T_50_02_04.F_06 | Long | Y/I | affectedTargetTypeCode + topologyRevisionId | P |
| incident | IncidentImpact.topologyRevisionId | T_50_02_04.F_07 | Long | Y/I | topology.TopologyRevision T_30_01_14.F_00 | E |
| incident | IncidentImpact.lossUnitId | T_50_02_04.F_08 | Long | Y/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| incident | IncidentImpact.evidenceDocumentVersionId | T_50_02_04.F_09 | Long | Y/I | documents.DocumentVersion T_40_05_05.F_00 | E |
| incident | IncidentImpact.assessedByActorId | T_50_02_04.F_10 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| incident | IncidentResponseAction.assignedActorId | T_50_02_05.F_07 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| incident | IncidentResponseAction.assignedByActorId | T_50_02_05.F_08 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| incident | IncidentResponseAction.completedByActorId | T_50_02_05.F_09 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| incident | IncidentInvestigation.recordedByActorId | T_50_02_06.F_05 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| incident | IncidentInvestigation.documentVersionId | T_50_02_06.F_06 | Long | Y/I | documents.DocumentVersion T_40_05_05.F_00 | E |
| incident | IncidentClosure.closedByActorId | T_50_02_07.F_05 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| incident | IncidentClosure.workflowInstanceId | T_50_02_07.F_06 | Long | N/I | workflow.WorkflowInstance T_20_03_06.F_00 | E |
| integrity | IntegrityProgram.ownerOrganizationUnitId | T_50_03_02.F_06 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| integrity | InspectionCampaign.ownerOrganizationUnitId | T_50_03_03.F_05 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| integrity | InspectionRun.toolReference | T_50_03_04.F_05 | String(160) | Y/I | Declaring owner evidence / external namespace | O |
| integrity | InspectionRun.inspectorActorId | T_50_03_04.F_06 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| integrity | InspectionRun.pipelineSegmentId | T_50_03_04.F_07 | Long | N/I | topology.PipelineSegment T_30_01_08.F_00 | D |
| integrity | InspectionRun.topologyRevisionId | T_50_03_04.F_08 | Long | N/I | topology.TopologyRevision T_30_01_14.F_00 | E |
| integrity | InspectionRun.reportDocumentVersionId | T_50_03_04.F_09 | Long | Y/I | documents.DocumentVersion T_40_05_05.F_00 | E |
| integrity | InspectionFinding.recordedByActorId | T_50_03_05.F_05 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| integrity | InspectionFinding.evidenceDocumentVersionId | T_50_03_05.F_06 | Long | Y/I | documents.DocumentVersion T_40_05_05.F_00 | E |
| integrity | DefectMeasurement.measurementUnitId | T_50_03_07.F_05 | Long | N/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| integrity | DefectMeasurement.measurementMetricId | T_50_03_07.F_06 | Long | N/I | reference.MeasurementMetric T_10_03_12.F_00 | D |
| integrity | DefectMeasurement.recordedByActorId | T_50_03_07.F_07 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| integrity | DefectMeasurement.evidenceDocumentVersionId | T_50_03_07.F_08 | Long | Y/I | documents.DocumentVersion T_40_05_05.F_00 | E |
| integrity | IntegrityAssessment.assessedByActorId | T_50_03_08.F_07 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| integrity | IntegrityAssessment.approvedByActorId | T_50_03_08.F_08 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| integrity | IntegrityAssessment.workflowInstanceId | T_50_03_08.F_09 | Long | Y/I | workflow.WorkflowInstance T_20_03_06.F_00 | E |
| integrity | IntegrityAssessment.evidenceDocumentVersionId | T_50_03_08.F_10 | Long | N/I | documents.DocumentVersion T_40_05_05.F_00 | E |
| integrity | IntegrityAssessment.pipelineSegmentId | T_50_03_08.F_11 | Long | N/I | topology.PipelineSegment T_30_01_08.F_00 | D |
| integrity | IntegrityAssessment.topologyRevisionId | T_50_03_08.F_12 | Long | N/I | topology.TopologyRevision T_30_01_14.F_00 | E |
| integrity | IntegrityRecommendation.recordedByActorId | T_50_03_09.F_05 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| integrity | IntegrityRecommendation.maintenanceWorkOrderId | T_50_03_09.F_06 | Long | Y/I | assets.MaintenanceWorkOrder T_30_02_11.F_00 | D |
| integrity | IntegrityCase.openedByActorId | T_50_03_10.F_06 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| integrity | IntegrityCase.closedByActorId | T_50_03_10.F_07 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| integrity | IntegrityCase.workflowInstanceId | T_50_03_10.F_08 | Long | Y/I | workflow.WorkflowInstance T_20_03_06.F_00 | E |
| leakdetection | LeakCandidate.correlationId | T_50_04_02.F_04 | String(160) | N/I | Declaring owner trace; opaque correlation | T |
| leakdetection | LeakCandidate.pipelineSegmentId | T_50_04_02.F_07 | Long | N/I | topology.PipelineSegment T_30_01_08.F_00 | D |
| leakdetection | LeakCandidate.topologyRevisionId | T_50_04_02.F_08 | Long | N/I | topology.TopologyRevision T_30_01_14.F_00 | E |
| leakdetection | LeakCandidate.recordedByActorId | T_50_04_02.F_09 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| leakdetection | LeakEvidenceLink.sourceKind | T_50_04_03.F_04 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| leakdetection | LeakEvidenceLink.sourceId | T_50_04_03.F_05 | Long | N/I | sourceKind | P |
| leakdetection | LeakEvidenceLink.linkedByActorId | T_50_04_03.F_06 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| leakdetection | LeakLocalizationEstimate.estimatedByActorId | T_50_04_04.F_08 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| leakdetection | LeakDetectionCase.openedByActorId | T_50_04_05.F_04 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| leakdetection | LeakDetectionCase.responsibleOrganizationUnitId | T_50_04_05.F_05 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| leakdetection | LeakCaseDecision.decidedByActorId | T_50_04_06.F_05 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| leakdetection | LeakCaseDecision.workflowInstanceId | T_50_04_06.F_06 | Long | Y/I | workflow.WorkflowInstance T_20_03_06.F_00 | E |
| leakdetection | LeakCaseDecision.alarmId | T_50_04_06.F_07 | Long | Y/I | alarm.Alarm T_50_01_02.F_00 | D |
| leakdetection | LeakCaseDecision.incidentId | T_50_04_06.F_08 | Long | Y/I | incident.Incident T_50_02_02.F_00 | D |
| leakdetection | LeakCaseDecision.evidenceDocumentVersionId | T_50_04_06.F_09 | Long | Y/I | documents.DocumentVersion T_40_05_05.F_00 | E |
| hse | HseCase.correlationId | T_50_05_02.F_06 | String(160) | N/I | Declaring owner trace; opaque correlation | T |
| hse | HseCase.reportedByActorId | T_50_05_02.F_07 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| hse | HseCase.responsibleOrganizationUnitId | T_50_05_02.F_08 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| hse | HseCase.incidentId | T_50_05_02.F_09 | Long | Y/I | incident.Incident T_50_02_02.F_00 | D |
| hse | HseCase.subjectTypeCode | T_50_05_02.F_10 | String(64) | Y/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| hse | HseCase.subjectId | T_50_05_02.F_11 | Long | Y/I | Engineering kind from subjectTypeCode + topologyRevisionId where required | P |
| hse | HseCase.topologyRevisionId | T_50_05_02.F_12 | Long | Y/I | topology.TopologyRevision T_30_01_14.F_00 | E |
| hse | HseCorrectivePreventiveAction.assignedActorId | T_50_05_03.F_09 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| hse | HseCorrectivePreventiveAction.completedByActorId | T_50_05_03.F_10 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| hse | HseCorrectivePreventiveAction.verifiedByActorId | T_50_05_03.F_11 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| hse | HseCorrectivePreventiveAction.verificationDocumentVersionId | T_50_05_03.F_12 | Long | Y/I | documents.DocumentVersion T_40_05_05.F_00 | E |
| hse | HseClosure.closedByActorId | T_50_05_04.F_03 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| hse | HseClosure.workflowInstanceId | T_50_05_04.F_04 | Long | N/I | workflow.WorkflowInstance T_20_03_06.F_00 | E |
| hse | HseClosure.closureDocumentVersionId | T_50_05_04.F_05 | Long | Y/I | documents.DocumentVersion T_40_05_05.F_00 | E |
| hse | ComplianceObligation.authorityReference | T_50_05_05.F_04 | String(160) | N/I | Declaring owner evidence / external namespace | O |
| hse | ComplianceObligation.ownerOrganizationUnitId | T_50_05_05.F_07 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| hse | ComplianceObligation.sourceDocumentVersionId | T_50_05_05.F_08 | Long | N/I | documents.DocumentVersion T_40_05_05.F_00 | E |
| hse | ComplianceAssessment.assessedByActorId | T_50_05_06.F_05 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| hse | ComplianceAssessment.evidenceDocumentVersionId | T_50_05_06.F_06 | Long | N/I | documents.DocumentVersion T_40_05_05.F_00 | E |
| hse | PermitToWork.targetTypeCode | T_50_05_07.F_04 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| hse | PermitToWork.targetId | T_50_05_07.F_09 | Long | N/I | targetTypeCode | P |
| hse | PermitToWork.requestedByActorId | T_50_05_07.F_10 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| hse | PermitToWork.approvedByActorId | T_50_05_07.F_11 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| hse | PermitToWork.workflowInstanceId | T_50_05_07.F_12 | Long | Y/I | workflow.WorkflowInstance T_20_03_06.F_00 | E |
| hse | PermitToWork.evidenceDocumentVersionId | T_50_05_07.F_13 | Long | Y/I | documents.DocumentVersion T_40_05_05.F_00 | E |
| analytics | AnalyticsDataset.ownerOrganizationUnitId | T_60_01_01.F_05 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| analytics | AnalyticsDataset.createdByActorId | T_60_01_01.F_06 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| analytics | AnalyticsDatasetVersion.schemaHash | T_60_01_02.F_02 | String(64) | N/I | Content fingerprint; no target lookup | O |
| analytics | AnalyticsDatasetVersion.dataHash | T_60_01_02.F_03 | String(64) | N/I | Content fingerprint; no target lookup | O |
| analytics | AnalyticsDatasetVersion.dataFileId | T_60_01_02.F_10 | Long | N/I | infra.File T_10_00_01.F_00 | E |
| analytics | AnalyticsDatasetVersion.createdByActorId | T_60_01_02.F_11 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| analytics | AnalyticsDatasetVersion.publishedByActorId | T_60_01_02.F_12 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| analytics | AnalyticsDatasetSource.sourceKind | T_60_01_03.F_02 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| analytics | AnalyticsDatasetSource.evidenceHash | T_60_01_03.F_04 | String(64) | N/I | Content fingerprint; no target lookup | O |
| analytics | AnalyticsDatasetSource.sourceRecordId | T_60_01_03.F_07 | Long | N/I | sourceKind + sourceRevisionKey | P |
| analytics | AnalyticsDatasetSource.evidenceFileId | T_60_01_03.F_08 | Long | N/I | infra.File T_10_00_01.F_00 | E |
| analytics | AnalyticsDefinition.ownerOrganizationUnitId | T_60_01_04.F_06 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| analytics | AnalyticsDefinition.createdByActorId | T_60_01_04.F_07 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| analytics | AnalyticsDefinitionVersion.contentHash | T_60_01_05.F_04 | String(64) | N/I | Content fingerprint; no target lookup | O |
| analytics | AnalyticsDefinitionVersion.definitionFileId | T_60_01_05.F_06 | Long | N/I | infra.File T_10_00_01.F_00 | E |
| analytics | AnalyticsDefinitionVersion.createdByActorId | T_60_01_05.F_07 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| analytics | AnalyticsRun.correlationId | T_60_01_06.F_07 | String(160) | N/I | Declaring owner trace; opaque correlation | T |
| analytics | AnalyticsRun.requestedByActorId | T_60_01_06.F_08 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| analytics | AnalyticsMetricValue.measurementUnitId | T_60_01_07.F_09 | Long | N/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| analytics | AnalyticsMetricValue.measurementMetricId | T_60_01_07.F_10 | Long | Y/I | reference.MeasurementMetric T_10_03_12.F_00 | D |
| analytics | AnalyticsInsight.evidenceHash | T_60_01_08.F_09 | String(64) | N/I | Content fingerprint; no target lookup | O |
| analytics | AnalyticsInsight.subjectTypeCode | T_60_01_08.F_10 | String(64) | Y/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| analytics | AnalyticsInsight.evidenceFileId | T_60_01_08.F_11 | Long | N/I | infra.File T_10_00_01.F_00 | E |
| analytics | AnalyticsInsight.subjectId | T_60_01_08.F_12 | Long | Y/I | Engineering kind from subjectTypeCode + topologyRevisionId where required | P |
| analytics | AnalyticsInsight.topologyRevisionId | T_60_01_08.F_13 | Long | Y/I | topology.TopologyRevision T_30_01_14.F_00 | E |
| analytics | AnalyticsInsight.adoptedPlanRevisionId | T_60_01_08.F_14 | Long | Y/I | planning.PlanRevision T_40_03_04.F_00 | E |
| risk | RiskRegister.ownerOrganizationUnitId | T_60_02_01.F_05 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| risk | RiskRegister.createdByActorId | T_60_02_01.F_06 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| risk | RiskMatrix.ownerOrganizationUnitId | T_60_02_02.F_05 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| risk | RiskMatrix.createdByActorId | T_60_02_02.F_06 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| risk | RiskMatrixVersion.definitionHash | T_60_02_03.F_04 | String(64) | N/I | Content fingerprint; no target lookup | O |
| risk | RiskMatrixVersion.definitionFileId | T_60_02_03.F_08 | Long | N/I | infra.File T_10_00_01.F_00 | E |
| risk | RiskMatrixVersion.createdByActorId | T_60_02_03.F_09 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| risk | RiskMatrixVersion.approvedByActorId | T_60_02_03.F_10 | Long | Y/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| risk | RiskMatrixVersion.workflowInstanceId | T_60_02_03.F_11 | Long | Y/I | workflow.WorkflowInstance T_20_03_06.F_00 | E |
| risk | RiskAssessment.subjectTypeCode | T_60_02_05.F_04 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| risk | RiskAssessment.subjectId | T_60_02_05.F_07 | Long | N/I | Engineering kind from subjectTypeCode + topologyRevisionId where required | P |
| risk | RiskAssessment.topologyRevisionId | T_60_02_05.F_08 | Long | Y/I | topology.TopologyRevision T_30_01_14.F_00 | E |
| risk | RiskAssessment.assessedByActorId | T_60_02_05.F_09 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| risk | RiskEvidenceLink.sourceKind | T_60_02_06.F_02 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| risk | RiskEvidenceLink.evidenceHash | T_60_02_06.F_04 | String(64) | N/I | Content fingerprint; no target lookup | O |
| risk | RiskEvidenceLink.sourceRecordId | T_60_02_06.F_06 | Long | N/I | sourceKind + sourceRevisionKey | P |
| risk | RiskEvidenceLink.evidenceFileId | T_60_02_06.F_07 | Long | N/I | infra.File T_10_00_01.F_00 | E |
| risk | RiskEvidenceLink.linkedByActorId | T_60_02_06.F_08 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| risk | RiskTreatmentAction.proposedByActorId | T_60_02_07.F_05 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| risk | RiskTreatmentAction.responsibleOrganizationUnitId | T_60_02_07.F_06 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| risk | RiskTreatmentAction.maintenanceWorkOrderId | T_60_02_07.F_07 | Long | Y/I | assets.MaintenanceWorkOrder T_30_02_11.F_00 | D |
| risk | RiskDecision.decidedByActorId | T_60_02_08.F_05 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| risk | RiskDecision.workflowInstanceId | T_60_02_08.F_06 | Long | Y/I | workflow.WorkflowInstance T_20_03_06.F_00 | E |
| simulation | SimulationModel.ownerOrganizationUnitId | T_60_03_01.F_05 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| simulation | SimulationModel.createdByActorId | T_60_03_01.F_06 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| simulation | SimulationModelVersion.specificationHash | T_60_03_02.F_02 | String(64) | N/I | Content fingerprint; no target lookup | O |
| simulation | SimulationModelVersion.topologyRevisionId | T_60_03_02.F_04 | Long | N/I | topology.TopologyRevision T_30_01_14.F_00 | E |
| simulation | SimulationModelVersion.specificationFileId | T_60_03_02.F_05 | Long | N/I | infra.File T_10_00_01.F_00 | E |
| simulation | SimulationModelVersion.declaredByActorId | T_60_03_02.F_06 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| simulation | SimulationScenario.ownerOrganizationUnitId | T_60_03_03.F_05 | Long | N/I | organization.OrganizationUnit T_10_02_11.F_00 | D |
| simulation | SimulationScenario.createdByActorId | T_60_03_03.F_06 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| simulation | SimulationScenarioAssumption.recordedByActorId | T_60_03_05.F_06 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| simulation | SimulationScenarioAssumption.evidenceFileId | T_60_03_05.F_07 | Long | Y/I | infra.File T_10_00_01.F_00 | E |
| simulation | SimulationBoundaryCondition.topologyNodeId | T_60_03_06.F_09 | Long | N/I | topology.TopologyNode T_30_01_10.F_00 | D |
| simulation | SimulationBoundaryCondition.measurementUnitId | T_60_03_06.F_10 | Long | N/I | reference.MeasurementUnit T_10_03_03.F_00 | D |
| simulation | SimulationInputSnapshot.manifestHash | T_60_03_07.F_02 | String(64) | N/I | Content fingerprint; no target lookup | O |
| simulation | SimulationInputSnapshot.manifestFileId | T_60_03_07.F_04 | Long | N/I | infra.File T_10_00_01.F_00 | E |
| simulation | SimulationInputSnapshot.capturedByActorId | T_60_03_07.F_05 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| simulation | SimulationInputReference.sourceKind | T_60_03_08.F_02 | String(64) | N/I | Source/target discriminator or namespace; pairs with the declaring record | O |
| simulation | SimulationInputReference.evidenceHash | T_60_03_08.F_04 | String(64) | N/I | Content fingerprint; no target lookup | O |
| simulation | SimulationInputReference.sourceRecordId | T_60_03_08.F_05 | Long | N/I | sourceKind + sourceRevisionKey | P |
| simulation | SimulationInputReference.evidenceFileId | T_60_03_08.F_06 | Long | N/I | infra.File T_10_00_01.F_00 | E |
| simulation | SimulationRun.correlationId | T_60_03_09.F_07 | String(160) | N/I | Declaring owner trace; opaque correlation | T |
| simulation | SimulationRun.requestedByActorId | T_60_03_09.F_10 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| simulation | SimulationResult.resultHash | T_60_03_10.F_01 | String(64) | N/I | Content fingerprint; no target lookup | O |
| simulation | SimulationResult.resultFileId | T_60_03_10.F_05 | Long | N/I | infra.File T_10_00_01.F_00 | E |
| simulation | SimulationResult.recordedByActorId | T_60_03_10.F_06 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |
| simulation | SimulationValidationFinding.evidenceHash | T_60_03_11.F_07 | String(64) | N/I | Content fingerprint; no target lookup | O |
| simulation | SimulationValidationFinding.evidenceFileId | T_60_03_11.F_08 | Long | N/I | infra.File T_10_00_01.F_00 | E |
| simulation | SimulationValidationFinding.verifiedByActorId | T_60_03_11.F_09 | Long | N/I | Actor identity/snapshot; Identity.User only when authenticated user is established by the owner contract | A |


R10 adds nullable, immutable scalar owner and binding references at F_12/F_13 with paired-positive check T_40_02_03_CK_02; both mandatory for R10 construction and null for legacy records. No cross-module physical FK or legacy ownership inference. Existing metric identity check and column order remain; fresh disposable schema verification is required. No migration/backfill or production schema compatibility claim.
