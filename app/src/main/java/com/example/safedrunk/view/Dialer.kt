package com.example.safedrunk.view

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
fun Context.openDialer (number: String){
    val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null))
    try {
        startActivity(intent)
    } catch (_: ActivityNotFoundException){

    }
}