package net.oxog.phonebox.deskpanel

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UsbSelectionTest {
    @Test fun usbIsUsedOnlyForTheSelectedComputer() {
        assertTrue(AgentLink.usbMatchesSelection(null, "windows"))
        assertTrue(AgentLink.usbMatchesSelection("windows", "WINDOWS"))
        assertFalse(AgentLink.usbMatchesSelection("mac", "windows"))
        assertFalse(AgentLink.usbMatchesSelection("mac", null))
    }
}
