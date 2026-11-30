package transferterminal.test;

import java.io.File;
import java.io.PrintWriter;
import java.nio.file.FileSystems;
import java.nio.file.Path;

import org.apache.commons.io.output.CloseShieldOutputStream;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.LauncherSession;
import org.junit.platform.launcher.TestPlan;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;
import org.junit.platform.reporting.legacy.xml.LegacyXmlReportGeneratingListener;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.event.FMLServerStartedEvent;

/**
 * Runs the JUnit 5 tests in this package once the dev server has started, as they need real items and AE2 loaded. The
 * game tests next to them are run by Horizon-QA. This mod is never published.
 */
@Mod(
    modid = "transferterminal-tests",
    name = "ME Transfer Terminal Dev Tests",
    version = "1.0",
    dependencies = "required-after:transferterminal")
public class TransferTerminalTestMod {

    @EventHandler
    public void onServerStarted(FMLServerStartedEvent event) {
        // https://junit.org/junit5/docs/current/user-guide/#launcher-api
        System.setProperty("junit.platform.reporting.open.xml.enabled", "false");
        final Path reportDir = FileSystems.getDefault()
            .getPath("./junit-out/")
            .toAbsolutePath();
        final File reportDirFile = reportDir.toFile();
        reportDirFile.mkdirs();
        final File[] oldReports = reportDirFile.listFiles();
        if (oldReports != null) {
            for (final File report : oldReports) {
                if (report.isFile() && report.getName()
                    .endsWith(".xml")) {
                    report.delete();
                }
            }
        }

        final LauncherDiscoveryRequest discovery = LauncherDiscoveryRequestBuilder.request()
            .selectors(DiscoverySelectors.selectPackage("transferterminal.test"))
            .build();
        final SummaryGeneratingListener summaryGenerator = new SummaryGeneratingListener();
        final TestExecutionSummary summary;
        try (PrintWriter stderrWriter = new PrintWriter(new CloseShieldOutputStream(System.err), true)) {
            final LegacyXmlReportGeneratingListener xmlGenerator = new LegacyXmlReportGeneratingListener(
                reportDir,
                stderrWriter);
            try (LauncherSession session = LauncherFactory.openSession()) {
                final Launcher launcher = session.getLauncher();
                final TestPlan plan = launcher.discover(discovery);
                launcher.registerTestExecutionListeners(summaryGenerator, xmlGenerator);
                launcher.execute(plan);
            }
            summary = summaryGenerator.getSummary();

            summary.printFailuresTo(stderrWriter, 32);
            summary.printTo(stderrWriter);
            stderrWriter.flush();
        }
        // A failure stops the dev server, so a run of the tests cannot pass by accident.
        if (summary.getTotalFailureCount() > 0 && FMLCommonHandler.instance()
            .getSide()
            .isServer()) {
            throw new RuntimeException("Some Transfer Terminal tests failed, see the log above");
        }
    }
}
