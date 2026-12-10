package org.litote.mastodon.ktor.sdk.read

import org.litote.mastodon.ktor.sdk.api.model.NotificationTypeEnum
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PushNotificationTest {
    @Test
    fun `GIVEN payload with string id and admin type WHEN parse THEN returns notification`() {
        val notification = PushNotification.parse("""{"notification_id":"12","notification_type":"admin.sign_up"}""")

        assertEquals(PushNotification("12", NotificationTypeEnum.ADMIN_SIGN_UP, null, null, null), notification)
    }

    @Test
    fun `GIVEN unknown type WHEN parse THEN type is UNKNOWN_`() {
        val notification = PushNotification.parse("""{"notification_id":12,"notification_type":"new_kind"}""")

        assertEquals(NotificationTypeEnum.UNKNOWN_, notification.notificationType)
    }

    @Test
    fun `GIVEN invalid payloads WHEN parse THEN throws IllegalArgumentException`() {
        assertFailsWith<IllegalArgumentException> { PushNotification.parse("not json") }
        assertFailsWith<IllegalArgumentException> { PushNotification.parse("[]") }
        assertFailsWith<IllegalArgumentException> { PushNotification.parse("""{"notification_type":"mention"}""") }
        assertFailsWith<IllegalArgumentException> { PushNotification.parse("""{"notification_id":""}""") }
    }
}
