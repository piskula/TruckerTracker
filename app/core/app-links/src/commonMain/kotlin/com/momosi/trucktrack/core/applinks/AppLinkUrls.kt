package com.momosi.trucktrack.core.applinks

internal const val APP_LINK_HOST = "transroute.org"

fun issueAppLinkUrl(issueId: Long): String = "https://$APP_LINK_HOST/issue/$issueId"
