package com.app.barsys.utils

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import com.app.barsys.R
import com.app.barsys.activities.BarsysMixOrder360Activity
import com.urbanairship.UAirship

class FreeMixerDialog(
    context: Context
) : Dialog(context) {
    private var dialog: Dialog = Dialog(context, R.style.MyCustomTheme)

    init {
        val rootview = layoutInflater.inflate(R.layout.fragment_free_mixer, null, false)
        dialog.setContentView(rootview)

        UAirship.shared().analytics.trackScreen(this.javaClass.simpleName)

        val nextBtn = rootview.findViewById<AppCompatButton>(R.id.nextBtn)
        val skipBtn = rootview.findViewById<TextView>(R.id.skipTv)
        dialog.setCanceledOnTouchOutside(false)
        nextBtn.setOnClickListener {
            hidedialog()
            context.startActivity(
                Intent(
                    context,
                    BarsysMixOrder360Activity::class.java
                )
            )
        }
        skipBtn.setOnClickListener {
            hidedialog()
        }
    }

    fun showdialog() {
        dialog.show()
    }

    fun hidedialog() {
        dialog.dismiss()
    }
}