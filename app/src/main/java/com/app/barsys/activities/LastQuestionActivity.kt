package com.app.barsys.activities

import android.content.Intent
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import com.app.barsys.R
import com.app.barsys.baseclass.BaseActivity
import com.app.barsys.interfaces.ResponseInterface
import com.app.barsys.models.AddPreferenceQuestionsModel
import com.app.barsys.models.OptionAnswerModel
import com.app.barsys.models.PreferenceQuestionsModel
import com.app.barsys.utils.Commons
import com.app.barsys.utils.Config
import com.app.barsys.utils.Constants
import com.google.android.flexbox.FlexboxLayout
import com.google.gson.JsonElement

class LastQuestionActivity : BaseActivity(), ResponseInterface {

    private lateinit var optionLayout: LinearLayout
    private var selectedCategories = 0
    private lateinit var questionTextView: TextView
    private lateinit var continueTv: TextView
    private lateinit var noDataFoundTv: TextView
    private lateinit var preferenceQuestionList: ArrayList<PreferenceQuestionsModel>
    private var currentQuestionPosition = 0
    private var selectedAnswerOptionList: ArrayList<OptionAnswerModel>? = ArrayList()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_last_question)
        init()
        getPreferenceQuestions(this, "1", Constants.GetPreferenceQuestion)

    }

    private fun setAnswerData(answerOptionList: ArrayList<OptionAnswerModel>) {
        val flexboxLayout: FlexboxLayout = findViewById(R.id.flexboxLayout)
        for (i in answerOptionList.indices) {
            var isItemClick = false
            val textView = TextView(this)
            textView.text = answerOptionList[i].title
            val layoutParams = FlexboxLayout.LayoutParams(
                FlexboxLayout.LayoutParams.WRAP_CONTENT,
                Commons().dpToPx2(38, this).toInt()
            )
            layoutParams.setMargins(
                0,
                Commons().dpToPx2(5, this).toInt(),
                Commons().dpToPx2(5, this).toInt(),
                0
            )
            textView.layoutParams = layoutParams
            textView.gravity = Gravity.CENTER
            textView.background =
                AppCompatResources.getDrawable(this, R.drawable.capsule_shape_round_corner)
            textView.setPadding(
                Commons().dpToPx2(17, this).toInt(),
                Commons().dpToPx2(5, this).toInt(),
                Commons().dpToPx2(17, this).toInt(),
                Commons().dpToPx2(5, this).toInt()
            )
            textView.textSize = Commons()
                .dpToPx2(4, this)
            var typeface: Typeface? = null
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                typeface = resources.getFont(R.font.inter_medium)
            }
            if (typeface != null) {
                textView.typeface = typeface
            }
            textView.setTextColor(resources.getColor(R.color.white))

            textView.setOnClickListener {
                isItemClick = !isItemClick
                if (isItemClick) {
                    selectedCategories++
                    textView.setTextColor(resources.getColor(R.color.black))
                    textView.background =
                        AppCompatResources.getDrawable(
                            this,
                            R.drawable.capsule_shape_fill_round_corner
                        )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        typeface = resources.getFont(R.font.inter_semibold)
                    }
                    if (typeface != null) {
                        textView.typeface = typeface
                    }
                    selectedAnswerOptionList!!.add(answerOptionList[i])
                } else {
                    selectedCategories--
                    textView.setTextColor(resources.getColor(R.color.white))
                    textView.background =
                        AppCompatResources.getDrawable(this, R.drawable.capsule_shape_round_corner)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        typeface = resources.getFont(R.font.inter_medium)
                    }
                    if (typeface != null) {
                        textView.typeface = typeface
                    }
                    selectedAnswerOptionList!!.remove(answerOptionList[i])
                }
            }
            flexboxLayout.addView(textView)
        }
    }


    private fun init() {
        val backImageView: ImageView = findViewById(R.id.back_btn)
        continueTv = findViewById(R.id.continueTv)
        optionLayout = findViewById(R.id.option_layout)
        questionTextView = findViewById(R.id.questionTextView)
        noDataFoundTv = findViewById(R.id.noDataFoundTv)

        backImageView.setOnClickListener { finish() }

        continueTv.setOnClickListener {
            if (selectedCategories < 3) {
                Commons.showMessage(this, resources.getString(R.string.str_select_atleast_3_categories))
                return@setOnClickListener
            }

            var preferenceQuestionModel: PreferenceQuestionsModel =
                preferenceQuestionList[currentQuestionPosition]

            var addPreferenceQuestionsModel = AddPreferenceQuestionsModel()

            addPreferenceQuestionsModel.fk_preferences_questions_id =
                preferenceQuestionModel.id
            addPreferenceQuestionsModel.fk_user_id = Config.getPrefInt(Constants.userId)
            addPreferenceQuestionsModel.title = preferenceQuestionModel.title
            addPreferenceQuestionsModel.descriptions = preferenceQuestionModel.descriptions
            addPreferenceQuestionsModel.fk_preferences_questions_answer_options_id =
                selectedAnswerOptionList!!.map { it.id }.joinToString(",")

            addPreferenceQuestions(
                this, addPreferenceQuestionsModel,
                Constants.AddPreferenceQuestion
            )
            /* Config.setPrefBoolean(Constants.preferenceTwo, true)
             showToast("Preferences are registered")
             val intent = Intent(this, HomeActivity::class.java)
             startActivity(intent)
             finishAffinity()*/
            // finish()
        }
    }

    override fun success(jsonElement: JsonElement?, tag: String?) {
        if (tag.equals(Constants.GetPreferenceQuestion, true)) {
            preferenceQuestionList =
                PreferenceQuestionsModel.getPreferenceQuestionList(jsonElement!!)

            if (preferenceQuestionList.isNotEmpty()) {
                questionTextView.visibility = View.VISIBLE
                continueTv.visibility = View.VISIBLE
                noDataFoundTv.visibility = View.GONE
                currentQuestionPosition = 0

                questionTextView.text = preferenceQuestionList[currentQuestionPosition].title
                setAnswerData(preferenceQuestionList[currentQuestionPosition].optionAnswerModelList)
            } else {
                questionTextView.visibility = View.GONE
                continueTv.visibility = View.GONE
                noDataFoundTv.visibility = View.VISIBLE
            }
        } else if (tag.equals(Constants.AddPreferenceQuestion, true)) {

            if (preferenceQuestionList.size - 1 > currentQuestionPosition) {
                currentQuestionPosition++
                selectedCategories = 0
                selectedAnswerOptionList!!.clear()
                setAnswerData(preferenceQuestionList[currentQuestionPosition].optionAnswerModelList)
            } else {
                Config.setPrefBoolean(Constants.preferenceTwo, true)
                showToast(resources.getString(R.string.str_preferences_are_registered))
                val intent = Intent(this, HomeActivity::class.java)
                startActivity(intent)
                finishAffinity()
            }

        }
    }
}