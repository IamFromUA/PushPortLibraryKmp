package dev.pushport.kmp

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PushPortTest {
    @Test fun tagsAndConsentReachOneNativeDriverWithValidatedIdentity() = runTest {
        val driver = FakeDriver(); val sdk = PushPort(driver)
        sdk.initialize(PushPortConfiguration(appId, consentRequired = true))
        sdk.setConsentGiven(true)
        sdk.setTags(mapOf("buyer" to "team1", "remove" to null))
        assertEquals("tags", BridgeStatus.json.decodeFromString<UserOperation>(driver.operation!!).kind)
        assertFailsWith<IllegalArgumentException> { sdk.login("victim", "invalid-proof") }
        assertFailsWith<IllegalArgumentException> { sdk.setTags(mapOf("x".repeat(65) to "value")) }
        sdk.login("account1", "a".repeat(43))
        assertEquals("account1", BridgeStatus.json.decodeFromString<UserOperation>(driver.operation!!).externalId)
        assertTrue(driver.consent)
    }
    private val appId = "6d632180-a023-4101-a4b1-9068404346f8"

    @Test fun applicationProfileIsAvailableFromNewAndOlderNativeBridges() = runTest {
        val driver = FakeDriver()
        val sdk = PushPort(driver)
        sdk.initialize(PushPortConfiguration(appId))
        assertEquals(AppProfile(), sdk.resolveAppProfile())
        val selected = BridgeStatus.json.decodeFromString<AppProfileSnapshot>("""{"appProfile":{"id":"shop","name":"Магазин","value":"catalog","parameters":{"1":"blue","Theme-ID_2":"Привет"}},"profileChecked":true}""")
        driver.select(selected)
        assertEquals(AppProfile("shop", "Магазин", "catalog", mapOf("1" to "blue", "Theme-ID_2" to "Привет")), sdk.resolveAppProfile())
        assertEquals(0, driver.permissionRequests)
    }

    @Test fun operationsRequireInitializationAndPreserveBinding() = runTest {
        val driver = FakeDriver()
        val sdk = PushPort(driver)
        assertFalse(sdk.status().configured)
        assertFailsWith<IllegalStateException> { sdk.sync() }
        assertFailsWith<IllegalArgumentException> { sdk.initialize(PushPortConfiguration("wrong")) }
        sdk.initialize(PushPortConfiguration(appId))
        assertTrue(sdk.status().configured)
        sdk.setSubscribed(false)
        sdk.setLocale("uk-UA")
        sdk.requestPermission()
        sdk.sync()
        assertFalse(sdk.status().subscribed)
        assertEquals("uk-UA", sdk.status().locale)
        assertEquals(1, driver.permissionRequests)
        assertEquals(1, driver.syncs)
        assertFailsWith<IllegalArgumentException> { sdk.initialize(PushPortConfiguration(appId, "https://another.example")) }
    }

    @Test fun invalidLocaleNeverReachesTheNativeDriver() = runTest {
        val driver = FakeDriver()
        val sdk = PushPort(driver)
        sdk.initialize(PushPortConfiguration(appId))
        assertFailsWith<IllegalArgumentException> { sdk.setLocale("../../private") }
        assertFailsWith<IllegalArgumentException> { sdk.setLocale("und") }
        assertEquals(null, sdk.status().locale)
        sdk.setLocale("de-DE")
        sdk.setLocale(null)
        assertEquals(null, sdk.status().locale)
    }

    @Test fun appleBridgeStatusAllowsAdditiveFieldsAndDoesNotRequireTokens() {
        val state = BridgeStatus.decode("""{"configured":true,"subscribed":false,"hasToken":true,"notificationsEnabled":true,"futureField":"value"}""")
        assertTrue(state.hasToken)
        assertFalse(state.subscribed)
    }
}

private class FakeDriver : PushPortDriver, AppProfileProvider {
    private var state = PushPortStatus()
    private var profile = AppProfileSnapshot()
    fun select(value: AppProfileSnapshot) { profile = value }
    override fun profileSnapshot() = profile
    var permissionRequests = 0
    var syncs = 0
    var operation: String? = null
    var consent = false
    override suspend fun updateUserJSON(value: String) { operation = value }
    override suspend fun setConsentGiven(value: Boolean) { consent = value }
    override suspend fun initialize(configuration: PushPortConfiguration) { state = state.copy(configured = true) }
    override fun status() = state
    override fun sync() { syncs++ }
    override suspend fun setSubscribed(value: Boolean) { state = state.copy(subscribed = value) }
    override suspend fun setLocale(languageTag: String?) { state = state.copy(locale = languageTag) }
    override suspend fun requestPermission() { permissionRequests++ }
}
