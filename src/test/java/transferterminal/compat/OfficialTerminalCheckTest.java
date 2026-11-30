package transferterminal.compat;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

public final class OfficialTerminalCheckTest {

    @Test
    public void findsTheTerminalHoweverItsNameIsWritten() {
        assertTrue(OfficialTerminalCheck.hasTerminalName(Arrays.asList("StorageBus", "TransferTerminal")));
        assertTrue(OfficialTerminalCheck.hasTerminalName(Collections.singletonList("TRANSFER_TERMINAL")));
        assertTrue(OfficialTerminalCheck.hasTerminalName(Collections.singletonList("WirelessTransferTerminal")));
        assertTrue(OfficialTerminalCheck.hasTerminalName(Collections.singletonList("Transfer Terminal")));
    }

    @Test
    public void ignoresOtherTerminalsAndTransferParts() {
        assertFalse(
            OfficialTerminalCheck.hasTerminalName(
                Arrays.asList("Terminal", "InterfaceTerminal", "PatternTerminal", "P2PTunnelME", "Transfer")));
        assertFalse(OfficialTerminalCheck.hasTerminalName(Collections.emptyList()));
    }

    @Test
    public void doesNotMistakeThisModForAnOfficialTerminal() {
        // This mod's own part lives in another package, so its presence must not look like AE2's.
        assertFalse(OfficialTerminalCheck.isPartClassPresent());
    }
}
