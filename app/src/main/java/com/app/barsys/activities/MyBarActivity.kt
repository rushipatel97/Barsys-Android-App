package com.app.barsys.activities

import android.app.Activity
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.fragments.MyBarFragment
import com.app.barsys.utils.Constants

class MyBarActivity : BaseActivity() {

    private var isFromControlCenter = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_bar)

        val intent = intent
        if (intent != null) {
            isFromControlCenter = intent.getBooleanExtra(Constants.isFromControlCenter, false)
        }

        val myBarFragment = MyBarFragment()
        val fragmentTransaction = supportFragmentManager.beginTransaction()
        if (isFromControlCenter) {
            val bundle = Bundle()
            bundle.putBoolean(Constants.isFromControlCenter, isFromControlCenter)
            myBarFragment.arguments = bundle
        }
        fragmentTransaction.replace(R.id.fragment_container, myBarFragment)
        //fragmentTransaction.addToBackStack(null)  // Optional: Add to back stack to allow user to navigate back
        fragmentTransaction.commit()
    }

    fun finishMyBarActivity() {
        finish()
    }

    fun callFunctionAtHomeActivity() {
        (activity as HomeActivity).clickOnBluetooth()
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