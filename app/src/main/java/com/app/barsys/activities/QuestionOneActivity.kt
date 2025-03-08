package com.app.barsys.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.AddPreferenceQuestionsModel
import com.app.barsys.models.OptionAnswerModel
import com.app.barsys.models.PreferenceQuestionsModel
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.app.barsys.utils.Constants.AddPreferenceQuestion
import com.app.barsys.utils.Constants.GetPreferenceQuestion
import com.google.gson.JsonElement

class QuestionOneActivity : BaseActivity(), ResponseInterface {
    private lateinit var que_1: LinearLayout
    private lateinit var que_2: LinearLayout
    private lateinit var que_3: LinearLayout
    private lateinit var que_one_iv: ImageView
    private lateinit var que_two_iv: ImageView
    private lateinit var que_three_iv: ImageView
    private lateinit var nextTv: TextView
    private lateinit var noDataFoundTv: TextView
    private lateinit var questionTextView: TextView
    private lateinit var answerOneTitle: TextView
    private lateinit var answerOneSubTitle: TextView
    private lateinit var answerTwoTitle: TextView
    private lateinit var answerTwoSubTitle: TextView
    private lateinit var answerThreeTitle: TextView
    private lateinit var answerThreeSubTitle: TextView
    private lateinit var try_again_btn: TextView
    private lateinit var bottomLayout: RelativeLayout
    private lateinit var alterDialog: RelativeLayout
    private lateinit var preferenceQuestionList: ArrayList<PreferenceQuestionsModel>
    private var isSelectAnyOption: Boolean = false
    private var currentQuestionPosition = 0
    private var whichSelect = -1
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_question_one)
        init()
        getPreferenceQuestions(this, "0", GetPreferenceQuestion)
    }

    private fun init() {
        registerScreenName(javaClass.simpleName)

        val isFromConfirmCode = intent.getBooleanExtra("isFromConfirmCode", false)
        val backImageView: ImageView = findViewById(R.id.back_btn)
        backImageView.setOnClickListener { v: View? -> finish() }
        que_1 = findViewById(R.id.que_1)
        que_2 = findViewById(R.id.que_2)
        que_3 = findViewById(R.id.que_3)
        que_one_iv = findViewById(R.id.que_one_iv)
        que_two_iv = findViewById(R.id.que_two_iv)
        que_three_iv = findViewById(R.id.que_three_iv)
        nextTv = findViewById(R.id.nextTv)
        noDataFoundTv = findViewById(R.id.noDataFoundTv)
        bottomLayout = findViewById(R.id.bottomLayout)
        alterDialog = findViewById(R.id.alterDialog)
        try_again_btn = findViewById(R.id.try_again_btn)
        questionTextView = findViewById(R.id.questionTextView)
        answerOneTitle = findViewById(R.id.answerOneTitle)
        answerOneSubTitle = findViewById(R.id.answerOneSubTitle)
        answerTwoTitle = findViewById(R.id.answerTwoTitle)
        answerTwoSubTitle = findViewById(R.id.answerTwoSubTitle)
        answerThreeTitle = findViewById(R.id.answerThreeTitle)
        answerThreeSubTitle = findViewById(R.id.answerThreeSubTitle)
        isSelectAnyOption = false

        que_1.setOnClickListener {
            que_one_iv.setImageDrawable(resources.getDrawable(R.drawable.select_round_2))
            que_two_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round_2))
            que_three_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round_2))
            isSelectAnyOption = true
            whichSelect = 0
        }
        que_2.setOnClickListener {
            que_one_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round_2))
            que_two_iv.setImageDrawable(resources.getDrawable(R.drawable.select_round_2))
            que_three_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round_2))
            isSelectAnyOption = true
            whichSelect = 1
        }
        que_3.setOnClickListener {
            que_one_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round_2))
            que_two_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round_2))
            que_three_iv.setImageDrawable(resources.getDrawable(R.drawable.select_round_2))
            isSelectAnyOption = true
            whichSelect = 2
        }
        try_again_btn.setOnClickListener {
            alterDialog.visibility = View.GONE
            bottomLayout.visibility = View.VISIBLE
        }
        nextTv.setOnClickListener {
            if (!isFromConfirmCode) {
                if (isSelectAnyOption) {

                    var preferenceQuestionModel: PreferenceQuestionsModel =
                        preferenceQuestionList[currentQuestionPosition]
                    var optionAnswerModel: OptionAnswerModel =
                        preferenceQuestionList[currentQuestionPosition].optionAnswerModelList[whichSelect]

                    var addPreferenceQuestionsModel = AddPreferenceQuestionsModel()

                    addPreferenceQuestionsModel.fk_preferences_questions_id =
                        preferenceQuestionModel.id
                    addPreferenceQuestionsModel.fk_user_id = Config.getPrefInt(Constants.userId)
                    addPreferenceQuestionsModel.title = preferenceQuestionModel.title
                    addPreferenceQuestionsModel.descriptions = preferenceQuestionModel.descriptions
                    addPreferenceQuestionsModel.fk_preferences_questions_answer_options_id =
                        optionAnswerModel.id.toString()

                    addPreferenceQuestions(this, addPreferenceQuestionsModel, AddPreferenceQuestion)
                    /* Config.setPrefBoolean(Constants.preferenceOne, true)
                     val intent = Intent(this, LastQuestionActivity::class.java)
                     startActivity(intent)*/
                    //finish()
                } else {
                    alterDialog.visibility = View.VISIBLE
                    bottomLayout.visibility = View.GONE
                }

            } else {
                val intent = Intent(this, HomeActivity::class.java)
                startActivity(intent)
                finishAffinity()
            }
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals(GetPreferenceQuestion, true)) {
            preferenceQuestionList =
                PreferenceQuestionsModel.getPreferenceQuestionList(jsonElement!!)
            if (preferenceQuestionList.isNotEmpty()) {
                currentQuestionPosition = 0
                setQuestionData()
            } else {
                bottomLayout.visibility = View.GONE
                questionTextView.visibility = View.GONE
                noDataFoundTv.visibility = View.VISIBLE
            }
        } else if (tag.equals(AddPreferenceQuestion, true)) {

            if (preferenceQuestionList.size - 1 > currentQuestionPosition) {
                currentQuestionPosition++
                resetData()
                setQuestionData()
            } else {
                Config.setPrefBoolean(Constants.preferenceOne, true)
                val intent = Intent(this, LastQuestionActivity::class.java)
                startActivity(intent)
            }

        }

    }

    private fun resetData() {
        whichSelect = -1
        isSelectAnyOption = false

        que_one_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round_2))
        que_two_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round_2))
        que_three_iv.setImageDrawable(resources.getDrawable(R.drawable.de_select_round_2))
    }

    private fun setQuestionData() {
        bottomLayout.visibility = View.VISIBLE
        questionTextView.visibility = View.VISIBLE
        noDataFoundTv.visibility = View.GONE

        questionTextView.text = preferenceQuestionList[currentQuestionPosition].title

        answerThreeTitle.visibility = View.VISIBLE
        answerThreeSubTitle.visibility = View.VISIBLE
        answerTwoTitle.visibility = View.VISIBLE
        answerTwoSubTitle.visibility = View.VISIBLE

        if (preferenceQuestionList[currentQuestionPosition].optionAnswerModelList.size == 2) {
            answerThreeTitle.visibility = View.INVISIBLE
            answerThreeSubTitle.visibility = View.INVISIBLE
        } else if (preferenceQuestionList[currentQuestionPosition].optionAnswerModelList.size == 1) {
            answerThreeTitle.visibility = View.INVISIBLE
            answerThreeSubTitle.visibility = View.INVISIBLE

            answerTwoTitle.visibility = View.INVISIBLE
            answerTwoSubTitle.visibility = View.INVISIBLE
        }
        val optionAnswerModelList =
            preferenceQuestionList[currentQuestionPosition].optionAnswerModelList

        for (i in optionAnswerModelList.indices) {
            when (i) {
                0 -> {
                    answerOneTitle.text = optionAnswerModelList[i].title
                    answerOneSubTitle.text = optionAnswerModelList[i].descriptions
                }

                1 -> {
                    answerTwoTitle.text = optionAnswerModelList[i].title
                    answerTwoSubTitle.text = optionAnswerModelList[i].descriptions
                }

                2 -> {
                    answerThreeTitle.text = optionAnswerModelList[i].title
                    answerThreeSubTitle.text = optionAnswerModelList[i].descriptions
                }
            }
        }
    }
}