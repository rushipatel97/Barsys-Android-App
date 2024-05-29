package com.app.barsys.activities

import android.app.Activity
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.fragments.MyBarFragment

class MyBarActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_bar)
        val fragmentTransaction = supportFragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.fragment_container, MyBarFragment())
        //fragmentTransaction.addToBackStack(null)  // Optional: Add to back stack to allow user to navigate back
        fragmentTransaction.commit()
    }

    fun updateTabScreen(tabPosition: Int) {
        val intent = Intent()
        intent.putExtra("tab", tabPosition)
        setResult(RESULT_OK, intent)
        finish()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1111 && resultCode == Activity.RESULT_OK) {
            val tabPosition = data?.getIntExtra("tab", 0)
            if (tabPosition != 0) {
                if (activity is HomeActivity) {
                    (activity as HomeActivity).setTab(tabPosition!!)
                }
            }

        }
    }
}