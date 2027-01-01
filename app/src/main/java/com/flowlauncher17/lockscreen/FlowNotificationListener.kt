package com.flowlauncher17.lockscreen

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class FlowNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification?) = Unit
    override fun onNotificationRemoved(sbn: StatusBarNotification?) = Unit
}
