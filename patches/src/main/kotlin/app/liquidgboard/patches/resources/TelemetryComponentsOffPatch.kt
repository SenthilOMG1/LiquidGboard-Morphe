package app.liquidgboard.patches.resources

import app.liquidgboard.patches.shared.GboardCompatibility
import app.liquidgboard.patches.shared.GboardResources
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.resourceXml

/** Debug, bug-report and on-device-training components that serve Google, not the typist. */
private val DISABLED_COMPONENTS = listOf(
    "WebDebugBridgeContentProvider", "AppDoctorReceiver", "DecoderStateReportActivity",
    "QualityBugReportActivity", "FeatureSplitDebugActivity", "ColdStartupTraceContentProvider",
    "LifeboatReceiver", "FeatureSplitMultiprocessMetricsService", "AccountRemovedBroadcastReceiver",
    "AccountsCapabilitiesChangedReceiver", "LinkReceivingLauncherActivity", "SharingLinkReceiveActivity",
    "CrossProfileConnector_Service", "CanInteractAcrossProfilesBroadcastReceiver",
    "ExampleStoreServiceMultiplexer", "SpeechPrecomputedFeatureExampleStoreService",
    "NwpSanityCheckEvalExampleStoreService", "LocalComputationResultHandlingService",
    "FederatedResultHandlingService",
)

val telemetryComponentsOffPatch = resourcePatch(
    name = "Disable Gboard telemetry components",
    description = "Turns off Gboard's debug, bug-report and federated-training components.",
    default = true,
) {
    compatibleWith(GboardCompatibility.GBOARD)

    execute {
        resourceXml(GboardResources.MANIFEST).use { manifest ->
            val application = manifest.elements("application").single()
            application.children.forEach { component ->
                val name = component.attribute("android:name") ?: return@forEach
                if (DISABLED_COMPONENTS.any { name.endsWith(".$it") }) {
                    component.setAttribute("android:enabled", "false")
                }
            }
        }
    }
}
