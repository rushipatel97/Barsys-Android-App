package com.app.barsys.utils

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.View
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.app.barsys.R
import com.app.barsys.database.AppDatabase
import com.app.barsys.database.IngredientsTable
import com.app.barsys.database.MixersTable
import com.app.barsys.models.CuratedIngredientsBaseModel
import com.app.barsys.models.CuratedIngredientsGarnishModel
import com.app.barsys.models.CuratedMixersBaseModel
import com.app.barsys.models.LiquorAndMixerItemModel
import com.app.barsys.models.RecipeIDNameModel
import com.app.barsys.models.RecipeModel
import com.app.barsys.models.StationModel
import com.google.gson.JsonElement
import com.google.gson.JsonParser
import java.io.IOException
import java.text.DecimalFormat
import java.text.Normalizer
import java.util.Locale
import java.util.TimeZone
import kotlin.math.ceil
import kotlin.math.round


object Constants {
    var isChangeTab = false
    var positionTab = 0
    var isCustomRecipeAdded = false
    const val deviceType = 0
    var deviceTypeConect = "nil"
    var deviceNameConect = "nil"
    var deviceDisconnectByUser = 0
    var parentEvent = ""
    var userLegacyEventID = ""
    const val connectedDevice = "connectedDevice"

    //public final static String clientId = "47447659942-gabodn7b5fhlsqtibu5lvhb2dgu3mvv5.apps.googleusercontent.com";
    //const val clientId = "47447659942-2gtdjukf50i8lbtkk0npv0c70qe80ev3.apps.googleusercontent.com"
    const val clientId = "47447659942-gabodn7b5fhlsqtibu5lvhb2dgu3mvv5.apps.googleusercontent.com"
    const val baseImagePath = "https://m2.cwspirits.com/media/catalog/product"
    const val yearsMessage =
        "Are you 21+?\n\nAre you 21 years or old and want to continue to CWS Spirits?"

    //0 for dev, 1 for live
    const val mode = 1
    const val mlString = " ML"
    const val ozString = " OZ"

    //intent tags
    const val isFromLogin = "isFromLogin"
    const val isFromMixologists = "isFromMixologists"
    const val isFromUserMigrationLogin = "isFromUserMigrationLogin"
    const val contentType = "contentType"
    const val contentId = "contentId"
    const val url = "url"
    const val terms = "terms"
    const val isPhoneVerify = "is_phone_verify"
    const val dialCode = "dialCode"

    //url tags
    const val migrationUrl = "https://migration.thebarsys.com/Login.html"
    const val termsServiceUrl = "https://barsys.com/terms-of-service"
    const val privacyPolicyUrl = "https://barsys.com/privacy-policy"

    //picker tags
    const val countryPicker = "COUNTRY_PICKER"
    const val isFromStarterKit = "StarterKit"
    const val isFromMixologist = "isFromMixologist"

    //keys
    const val isFromStationActivity = "isFromStationActivity"
    const val station = "Station"
    const val isFromControlCenter = "isFromControlCenter"

    //api tags
    const val loginV1 = "loginV1"
    const val verifyPhone = "verifyPhone"
    const val verifyPhoneAcc = "verifyPhoneAcc"
    const val updateUser = "updateUser"

    //parcelable tags
    const val userModel = "userModel"

    /*Preferences tags*/
    const val codeVerified = "codeVerified"
    const val hostModePassCode = "hostModePassCode"
    const val authToken = "authenticationToken"
    const val userId = "userId"
    const val uniqueId = "uniqueId"
    const val userSessionId = "userSessionId"
    const val userName = "userName"
    const val preferenceOne = "preferenceOne"
    const val preferenceTwo = "preferenceTwo"
    const val preferenceThree = "preferenceThree"
    const val emailAddress = "emailAddress"
    const val userDisplayImage = "userDisplayImage"
    const val phoneNumber = "phoneNumber"
    const val userEmail = "userEmail"
    const val userType = "userType"
    const val userDob = "userDob"
    const val deviceName360 = "deviceName360"
    const val deviceNameCoaster = "deviceNameCoaster"
    const val userHardware = "userHardware"
    const val usermagentoStoreUserId = "usermagentoStoreUserId"
    const val ingredientBaseVersion = "ingredientBaseVersion"
    const val ingredientMixerVersion = "ingredientMixerVersion"
    const val mixlistVersion = "mixlistVersion"
    const val mixologistVersion = "mixologistVersion"
    const val barsVersion = "barsVersion"
    const val blogsVersion = "blogsVersion"
    const val iceVersion = "iceVersion"
    const val parentIngredientVersion = "parentIngredientVersion"
    const val ingredientBrandVersion = "ingredientBrandVersion"
    const val videosVersion = "videosVersion"
    const val garnishVersion = "garnishVersion"
    const val glassVersion = "glassVersion"
    const val curatedRecipeVersion = "curatedRecipeVersion"
    const val metaDataDownloaded = "metaDataDownloaded"
    const val newDatabaseIntegrated = "newDatabaseIntegrated"
    const val introScreens = "introScreens"
    const val isMlSelect = "isMlSelect"
    const val versionNumberShown = "versionNumber"
    const val followingRecipeIds = "followingRecipeIds"
    const val STORAGE_PERMISSION_CODE = 101
    const val REQUEST_CAMERA_PERMISSION = 102
    const val NOTIFICATION_PERMISSION_REQUEST_CODE = 105
    const val setSevenDaysAfterTime = "setSevenDaysAfterTime"
    const val setOneDayAfterDate = "setOneDayHoursAfterTime"
    const val isFromPerishableDialog = "isFromPerishableDialog"
    const val isZeroProof = "isZeroProof"
    const val isFromPartyMode = "isFromPartyMode"
    const val fromPartyMode = "fromPartyMode"
    const val bundleParams = "bundleParams"
    const val isOpenMyMixlist = "isOpenMyMixList"
    const val isOpenStarterKit = "isOpenStarterKit"
    const val playListId = "playListId"
    const val isFromMyMixList = "isFromMyMixList"
    const val requestCodeForActivityResult = 1000
    const val recipeID = "recipeID"
    const val isFromPartyModeMixlistDetails = "isFromPartyModeMixlistDetails"
    const val isSerializableExtra = "isSerializableExtra"
    const val isFromStationCleanUp = "isFromStationCleanUp"
    var isScreenRedirection = "isScreenRedirection"
    var isCraftScreenRedirection = "isCraftScreenRedirection"
    var isDeviceConnectRedirection = "isDeviceConnectRedirection"
    var isMultipleMixlist = "isMultipleMixlist"
    var isIngredients = "isIngredients"
    var barsys_C = "BARSYS_C"
    var barsys_360 = "BARSYS_360"
    var basys_360 = "BASYS_360"

    /*Version Keys*/
    const val ingredientBase = "Ingredient Base Version"
    const val ingredientBrand = "Ingredient Brand Version"
    const val garnish = "Garnish Version"
    const val glass = "Glass Version"
    const val curatedRecipe = "Curated Recipe Version"
    const val ingredientsMixer = "Ingredient Mixer Version"
    const val playlist = "Playlist Version"
    const val bars = "Bars Version"
    const val mixologist = "Mixologist Version"
    const val blogs = "Blogs Version"
    const val ice = "Ice Version"
    const val videos = "Videos Version"
    const val parentIngredient = "Parent Ingredient Version"

    /*Api Call Tags*/
    const val ZipCodeCall = "zipCodeCall"
    const val BarsysInstacartCall = "barsysInstacartCall"
    const val GetBuParentIngredients = "getBuParentIngredients"
    const val GetVersion = "getVersion"
    const val FreeMixOrderCall = "free360MixApiCall"
    const val ShippingInfoCall = "shippingInfoCall"
    const val LoginApiCall = "loginApiCall"
    const val SignUpApiCall = "signUpApiCall"
    const val FacebookApiCall = "facebookApiCall"
    const val GoogleApiCall = "googleApiCall"
    const val maxCountRecipe = 10
    const val maxCountIngredient = 10
    const val maxCountPost = 10
    const val ForgotPasswordApiCall = "forgotPasswordApiCall"
    const val IngredientsBrandCall = "ingredientsBrandCall"
    const val IngredientsApiCall = "ingredientsApiCall"
    const val IngredientMixerApiCall = "ingredientMixerApiCall"
    const val SearchMappingApiCall = "searchMappingApiCall"
    const val GarnishApiCall = "garnishApiCall"
    const val GlassApiCall = "glassApiCall"
    const val IceApiCall = "iceApiCall"
    const val RecipeApiCall = "recipeApiCall"
    const val FirstRecipeApiCall = "firstRecipeApiCall"
    const val VersionApiCall = "versionApiCall"
    const val FirstVersionApiCall = "FirstVersionApiCall"
    const val GetExploreVideos = "getExploreVideos"
    const val GetExploreCoasterVideos = "getExploreCoasterVideos"
    const val CheckCoasterConnection = "checkCoasterConnection"
    const val CheckBarsys360Connection = "checkBarsys360Connection"
    const val GetCocktailOfTheMonth = "getCocktailOfTheMonth"
    const val ViewListForRecipe = "viewListForRecipe"
    const val IngredientViewList = "ingredientViewList"
    const val PostViewList = "postViewList"
    const val PopularDrinks = "popularDrinks"
    const val PlayListApiCall = "playListApiCall"
    const val PlayListApiCall1 = "playListApiCall1"
    const val PlayListApiCall2 = "playListApiCall2"
    const val PlayListApiCall3 = "playListApiCall3"
    const val PlayListApiCall4 = "playListApiCall4"
    const val UserRecommendations = "userRecommendations"
    const val UserMixlogists = "userMixologists"
    const val getBarsData = "getBarsData"
    const val ShoppingList = "shoppingList"
    const val AddShoppingList = "addShoppingList"
    const val DeleteShoppingList = "deleteShoppingList"
    const val DeleteShoppingListAll = "deleteShoppingListAll"
    const val DeletePlaylistRecipe = "deletePlaylistRecipe"
    const val CATEGORIES = "categories"
    const val Session = "Session"
    const val StatUserEventLike = "statUserEventLike"
    const val StatUserEventView = "statUserEventView"
    const val StatUserEventMake = "statUserEventMake"
    const val StatSearchEvent = "statSearchEvent"
    const val UpdateStatUserEventMake = "updateStatUserEventMake"
    const val InterCuratedBase = "interCuratedBase"
    const val InterCuratedMixer = "interCuratedMixer"
    const val GetUserPlaylist = "getUserPlaylist"
    const val GetUserPlaylistMapping = "getUserPlaylistMapping"
    const val PostUserPlaylist = "postUserPlaylist"
    const val UpdateUserPlaylist = "updateUserPlaylist"
    const val DeleteUserPlaylist = "deleteUserPlaylist"
    const val PostPlaylistRecipes = "postPlaylistRecipes"
    const val UploadImage = "uploadImage"
    const val GetUserBases = "getUserBases"
    const val GetUserBrands = "getUserBrands"
    const val GetUserMixers = "getUserMixers"
    const val AddUserBases = "addUserBases"
    const val AddUserMixers = "addUserMixers"
    const val AddUserBrands = "addUserBrands"
    const val BarcodeApi = "barcodeApi"
    const val DeleteUserRecipe = "deleteUserRecipe"
    const val GetFollowersRecipe = "getFollowersRecipe"
    const val GetFollowing = "getFollowing"
    const val Followuser = "followuser"
    const val Unfollowuser = "unfollowuser"
    const val DonotShowProgress = "DonotShowProgress"
    const val PostStationCleaning = "postStationCleaning"
    const val DeleteStationCleaning = "deleteStationCleaning"
    const val GetStations = "getStations"
    const val PostStations = "PostStations"
    const val PutStations = "PutStations"
    const val DeleteStations = "DeleteStations"
    const val CwsCategories = "cwscategories"
    const val DeleteUserAccount = "deleteUserAccount"
    const val IsTermAccepted = "isTermAccepted"
    const val TermAccepted = "TermAccepted"
    const val addActivity = "addActivity"
    const val UserRecipeGetApiCall = "userRecipeGetApiCall"
    const val UserRecipeGetApiCall2 = "userRecipeGetApiCall2"
    const val UserRecipePostApiCall = "userRecipePostApiCall"
    const val UserRecipePutApiCall = "userRecipePutApiCall"
    const val UserRecipeDelApiCall = "userRecipeDelApiCall"
    const val UserRecipeDetailGetApiCall = "userRecipeDetailGetApiCall"
    const val UserRecipeCustomGetApiCall = "userRecipeCustomGetApiCall"
    const val UserPopularDrinks = "userPopularDrinks"
    const val GetBrandCategory = "getBrandCategory"
    const val GetBlogs = "GetBlogs"
    const val GetTags = "GetTags"
    const val UserIngredientsGetApiCall = "userIngredientsGetApiCall"
    const val UserIngredientsPostApiCall = "userIngredientsPostApiCall"
    const val UserIngredientsPutApiCall = "userIngredientsPutApiCall"
    const val UserIngredientsDelApiCall = "userIngredientsDelApiCall"
    const val UserIngredientsDetailGetApiCall = "userIngredientsDetailGetApiCall"
    const val UserGarnishGetApiCall = "userGarnishGetApiCall"
    const val UserGarnishPostApiCall = "userGarnishPostApiCall"
    const val UserGarnishPutApiCall = "userGarnishPutApiCall"
    const val UserGarnishDelApiCall = "userGarnishDelApiCall"
    const val UserGarnishDetailGetApiCall = "userGarnishDetailGetApiCall"
    const val UserInventoryBaseGetApiCall = "userInventoryBaseGetApiCall"
    const val UserInventoryMixerGetApiCall = "userInventoryMixerGetApiCall"
    const val UserInventoryBaseGetApiCallL = "userInventoryBaseGetApiCallL"
    const val UserInventoryMixerGetApiCallL = "userInventoryMixerGetApiCallL"
    const val DeleteUserInventoryBaseGetApiCall = "deleteUserInventoryBaseGetApiCall"
    const val DeleteUserInventoryMixerGetApiCall = "deleteUserInventoryMixerGetApiCall"
    const val AddUserInventoryBaseGetApiCall = "addUserInventoryBaseGetApiCall"
    const val AddMultipleUserInventoryBaseGetApiCall = "addMultipleUserInventoryBaseGetApiCall"
    const val AddUserInventoryMixerGetApiCall = "addUserInventoryMixerGetApiCall"
    const val AddMultipleUserInventoryMixerGetApiCall = "AddMultipleUserInventoryMixerGetApiCall"
    const val AddCoasterIngredient = "AddCoasterIngredient"
    const val GetUserFavoritesApiCall = "getUserFavoritesApiCall"
    const val PostUserFavoritesApiCall = "postUserFavoritesApiCall"
    const val PostShareApiCall = "postShareApiCall"
    const val LikePostApiCall = "likePostApiCall"
    const val PostCountApiCall = "postCountApiCall"
    const val GetBrandVideo = "getBrandVideo"
    const val GetMixologists = "getMixologists"
    const val GetMixologistsDrinks = "getMixologistsDrinks"
    const val GetDrinkDetail = "getDrinkDetail"
    const val GetPreferenceQuestion = "getPreferenceQuestion"
    const val GetLastPreferenceQuestion = "getLastPreferenceQuestion"
    const val AddPreferenceQuestion = "addPreferenceQuestion"
    const val AddLastPreferenceQuestion = "addLastPreferenceQuestion"
    const val isCoasterOnBoardOpen = "isCoasterOnBoardOpen"
    const val is360OnBoardOpen = "is360OnBoardOpen"
    const val MoreOptionRequestCode = 555
    const val IS_BARSYS_COSTER = 0
    const val IS_BARSYS_360 = 1
    const val IS_BARSYS_2_0 = 2
    const val RESULT_CLOSE_ALL = 0
    var MULTIPLE_MIX_ID = 0
    var MULTIPLE_MIX_LIST_ID = 0
    var BARLIST = ArrayList<RecipeIDNameModel>()
    var BARNAME = ""
    var BarsysWebAPP = "BarsysWebAPP"

    /*Alert Messages*/
    const val enterUserName = "Please enter username"
    const val enterEmailAddress = "Please enter email address"
    const val enterValidEmailAddress = "Please enter a valid email address"
    const val enterPassword = "Please enter your password"
    const val enterConfirmPassword = "Please enter confirm password"
    const val passwordsDonotMatch = "Passwords do not match"
    const val noInternet = "Please check your internet connection"
    const val apiFailed = "Some error occurred, please try again"
    fun getMetricName(value: Int): String {
        //0->Piece 1->Pinch 2->Teaspoons 3->Strip 4->Dash 5->Drop >Splash(es) 7->Barspoon
        if (value == 0) {
            return "Piece(s)"
        } else if (value == 1) {
            return "Pinch(s)"
        } else if (value == 2) {
            return "Teaspoons(s)"
        } else if (value == 3) {
            return "Strip(s)"
        } else if (value == 4) {
            return "Dash(es)"
        } else if (value == 5) {
            return "Drop(s)"
        } else if (value == 6) {
            return "Splash(es)"
        } else if (value == 7) {
            return "Barspoon(s)"
        }
        return ""
    }

    fun setMixTechnique(value: String?, shakenTextTextView: TextView) {
        if (value == null || value.equals("", ignoreCase = true)) {
            shakenTextTextView.visibility = View.GONE
            return
        }
        if (value.equals("1", ignoreCase = true)) {
            shakenTextTextView.text = "Shaken"
        } else if (value.equals("2", ignoreCase = true)) {
            shakenTextTextView.text = "Stirred"
        } else if (value.equals("3", ignoreCase = true)) {
            shakenTextTextView.text = "Stir with Ice and Strain"
        } else {
            shakenTextTextView.visibility = View.GONE
        }
    }

    enum class Type(var i: Int, var typeName: String) {
        Vodka(0, "Vodka"), Gin(1, "Gin"), Tequila(2, "Tequila"), Rum(3, "Rum"), Whiskey(
            4,
            "Whiskey"
        ),
        Vermouth(5, "Vermouth"), Brandy(6, "Brandy"), Other(7, "Other"), Mixer(8, "Mixer")
    }

    fun getFinalMixers(context: Context): List<MixersTable> {
        val ingredientsTables: MutableList<MixersTable> = ArrayList()
        val topMixers = arrayListOf(
            "Soda Water",
            "Tonic Water",
            "Cola",
            "Cranberry Juice",
            "Orange Juice",
            "Lemonade",
            "Lime Juice",
            "Sour Mix",
            "Simple Syrup",
            "Grenadine Syrup"
        )

        for (mixer in topMixers) {
            val ingredientsTable =
                AppDatabase.getDatabase(context)!!.mixersDao()!!.getIngredientsByName(mixer)
            ingredientsTables.add(ingredientsTable)
        }

        return ingredientsTables
    }

    fun getFinalLiquors(context: Context): List<IngredientsTable> {
        val ingredientsTables: MutableList<IngredientsTable> = ArrayList()
        val topLiquors = listOf(
            "Vodka", "Whiskey", "Bourbon Whiskey", "Tequila", "Gin", "White Rum", "Black Rum"
        )

        for (liquor in topLiquors) {
            val ingredientsTable =
                AppDatabase.getDatabase(context)!!.ingredientsDao()!!.getIngredientsByName(liquor)

            if (ingredientsTable != null) {
                ingredientsTables.add(ingredientsTable)
            }

        }

        return ingredientsTables
    }

    fun isStoragePermissionGranted(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return true
        } else {
            return ContextCompat.checkSelfPermission(
                context, Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }

    }

    fun isCameraPermissionGranted(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

    }

    fun requestCameraPermission(context: Activity) {
        ActivityCompat.requestPermissions(
            context, arrayOf(Manifest.permission.CAMERA), REQUEST_CAMERA_PERMISSION
        )
    }

    fun requestStoragePermission(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

        } else {
            ActivityCompat.requestPermissions(
                context as Activity, arrayOf(
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ), STORAGE_PERMISSION_CODE
            )
        }

    }

    fun generatePickerValues(minValue: Double, maxValue: Double, step: Double): Array<String> {
        val values = mutableListOf<String>()
        var value = minValue
        while (value <= maxValue) {
            values.add(String.format("%.2f", value))
            value += step
        }
        return values.toTypedArray()
    }

    fun generateTwoDigitValues(minValue: Int, maxValue: Int): Array<String> {
        return (minValue..maxValue).map { String.format("%02d", it) }.toTypedArray()
    }

    private var currentInstance: Long = 0
    fun performListener(): Boolean {
        if ((currentInstance + 500) > System.currentTimeMillis()) {
            return true
        }
        currentInstance = System.currentTimeMillis()
        return false
    }

    fun showSettingsAlertDialog(context: Context, packageName: String) {
        val builder = AlertDialog.Builder(context, R.style.CustomAlertDialogStyle)
        builder.setTitle("Permission Required")
        builder.setMessage("Please grant permission in App Settings to continue")

        builder.setPositiveButton("Settings") { dialogInterface: DialogInterface, i: Int ->
            dialogInterface.dismiss()
            openAppSettings(context, packageName)
        }

        builder.setNegativeButton("Cancel") { dialogInterface: DialogInterface, i: Int ->
            dialogInterface.dismiss()
        }

        builder.show()
    }

    fun showSettingsAlertDialogForNearBy(context: Context, packageName: String) {
        val builder = AlertDialog.Builder(context, R.style.CustomAlertDialogStyle)
        builder.setTitle("Permission Required")
        builder.setMessage("Please enable Nearby devices permission from Settings")

        builder.setPositiveButton("Settings") { dialogInterface: DialogInterface, i: Int ->
            dialogInterface.dismiss()
            openAppSettings(context, packageName)
        }

        builder.setNegativeButton("Cancel") { dialogInterface: DialogInterface, i: Int ->
            dialogInterface.dismiss()
        }

        builder.show()
    }

    fun openAppSettings(context: Context, packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        val uri = Uri.fromParts("package", packageName, null)
        intent.data = uri
        context.startActivity(intent)
    }

    fun getOZToML(quantity: String?): String {
        if (quantity == null) {
            return "0"
        }
        val qty = quantity.replace(",", ".")
        if (qty.trim().equals("", ignoreCase = true)) {
            return "0"
        }
        val f = qty.toFloat() / 29.5735
        return String.format("%.2f", f)
    }

    fun getMLFromOz(ounces: Double): Double {
        val quantity = ounces * 29.5735
        return String.format("%.2f", quantity).toDouble()
    }

    fun getMLFromOzRoundUp(ounces: Double): Double {
        val quantity = ounces * 29.5735
        return ceil(quantity)
    }

    fun getMLFromRoundUp(ounces: Double): Double {
        return round(ounces)
    }

    fun ozConverter(mlValue: Double): Double {
        return (mlValue / 29.5735)
    }

    fun mlConverter(ozValue: Double): Double {
        return (ozValue * 29.5735)
    }

    fun getCountryFromTimezone(context: Context): String? {
        val timezoneId = TimeZone.getDefault().id/*val country = TimeZone.getAvailableIDs()
            .map { id -> TimeZone.getTimeZone(id) }
            .firstOrNull { tz -> tz.id == timezoneId }
            ?.toZoneId()
            ?.let { zoneId ->
                val region = ZoneId.of(zoneId.id)
                    .getDisplayName(TextStyle.FULL, Locale.getDefault())
                val countryName = region.substringAfterLast(' ')
                // You may want to handle special cases or exceptions here
                countryName
            }*/
        return timezoneId
    }

    var count = 1 // Global variable to keep track of the numeric prefix count

    fun addNumericPrefixIfMissing(sentence: String, currentCountTemp: Int): String {
        var currentCount = currentCountTemp
        // Regular expression to check if the sentence starts with a numeric prefix
        val regex = Regex("^\\d+\\..*")

        // Splitting the sentence into lines
        val lines = sentence.split("\n\n")

        // Reconstructing the sentence with numeric prefixes
        val reconstructedSentence = StringBuilder()
        for (line in lines) {
            // If the line doesn't start with a numeric prefix, add it
            if (!regex.matches(line.trim()) && lines.get(lines.size - 1) != line) {
                reconstructedSentence.append("${currentCount + 1}.$line\n\n")
                currentCount++
            } else {
                reconstructedSentence.append("$line\n\n")
            }
        }

        return reconstructedSentence.toString().trim()
    }

    fun addNewLinesIfMissing(input: String): String {
        // Check if the string contains newline characters
        return if (!input.contains("\n")) {
            // Use a regex to dynamically find and add newlines before numbered steps
            input.replace(Regex("(\\d+\\.)"), "\n\n$1").trim()
        } else {
            // Return the original string if it already contains newlines
            input
        }
    }

    fun readJsonFromAssets(context: Context, fileName: String): JsonElement? {
        val json: String?
        try {
            val inputStream = context.assets.open(fileName)
            json = inputStream.bufferedReader().use { it.readText() }
            val jsonElement = JsonParser.parseString(json)
            return jsonElement
        } catch (ex: IOException) {
            ex.printStackTrace()
            return null
        }
    }

    /*fun setCustomRecipeData(context: Context, recipeId: Int): RecipeModel {
        val userRecipeModel =
            AppDatabase.getDatabase(context)?.userRecipeDao()?.getById(recipeId)!!

        val recipeModel = RecipeModel()
        recipeModel.name = userRecipeModel.name
        recipeModel.additionalInstrucutions = userRecipeModel.additionalInstrucutions
        recipeModel.isCustom = 1
        recipeModel.id = userRecipeModel.id
        recipeModel.image = userRecipeModel.image
        recipeModel.description = userRecipeModel.description
        recipeModel.fkIngredientGlass = userRecipeModel.fkIngrediendGlass
        recipeModel.fkIngredientIce = userRecipeModel.fkIngredientIce
        recipeModel.iceQuantValue = userRecipeModel.iceQuantValue.toDouble()
        recipeModel.authorName = userRecipeModel.authorName
        recipeModel.likedByYou = userRecipeModel.likedByYou

        val mixers: ArrayList<CuratedMixersBaseModel> = ArrayList()

        val userCuratedMixersBaseModels =
            AppDatabase.getDatabase(context)?.userCuratedMixerBaseDao()?.getAll(recipeId)

        for (mixer in userCuratedMixersBaseModels!!) {
            val curatedMixer = CuratedMixersBaseModel()
            curatedMixer.id = mixer.id
            curatedMixer.mixerQuantValue = mixer.mixerQuantValue
            curatedMixer.mixerQuantMetric = mixer.mixerQuantMetric
            curatedMixer.name = mixer.name
            curatedMixer.fkIngredientMixer = mixer.fkIngredientMixer
            mixers.add(curatedMixer)
        }
        recipeModel.curatedMixersBaseModels = mixers

        val bases: ArrayList<CuratedIngredientsBaseModel> = ArrayList()

        val userCuratedIngredientsBaseModel =
            AppDatabase.getDatabase(context)?.userCuratedIngredientsBaseDao()?.getAll(recipeId)

        for (mixer in userCuratedIngredientsBaseModel!!) {
            val curatedMixer = CuratedIngredientsBaseModel()
            curatedMixer.id = mixer.id
            curatedMixer.baseQuantValue = mixer.baseQuantValue!!.toDouble()
            curatedMixer.name = mixer.name
            curatedMixer.fkIngredientBase = mixer.fkIngredientBase
            bases.add(curatedMixer)
        }
        recipeModel.curatedIngredientsBaseModels = bases

        val garnishes: ArrayList<CuratedIngredientsGarnishModel> = ArrayList()

        val userCuratedIngredientsGarnishModels =
            AppDatabase.getDatabase(context)?.userCuratedIngredientsGarnishDao()
                ?.getAllById(recipeId)

        for (mixer in userCuratedIngredientsGarnishModels!!) {
            if (mixer.requiredExtra == 1) {
                val curatedMixer = CuratedIngredientsGarnishModel()
                curatedMixer.name = AppDatabase.getDatabase(context)?.garnishDao()
                    ?.getNameById(mixer.fkIngredientGarnish)
                curatedMixer.fkIngredientGarnish = mixer.fkIngredientGarnish
                curatedMixer.garnishQuantValue = mixer.garnishQuantValue!!.toDouble()
                curatedMixer.garnishQuantMetric = mixer.garnishQuantMetric!!.toInt()
                curatedMixer.requiredExtra = mixer.requiredExtra
                garnishes.add(curatedMixer)
            }

        }
        recipeModel.curatedIngredientsGarnishModels = garnishes

        return recipeModel
    }*/

    fun setCustomRecipeData(context: Context, recipeId: Int): RecipeModel? {
        val userRecipeModel = AppDatabase.getDatabase(context)?.userRecipeDao()?.getById(recipeId)

        if (userRecipeModel != null) {
            val recipeModel = RecipeModel()
            recipeModel.name = userRecipeModel.name
            recipeModel.additionalInstrucutions = userRecipeModel.additionalInstrucutions
            recipeModel.isCustom = 1
            recipeModel.id = userRecipeModel.id
            recipeModel.image = userRecipeModel.image
            recipeModel.description = userRecipeModel.description
            recipeModel.fkIngredientGlass = userRecipeModel.fkIngrediendGlass
            recipeModel.fkIngredientIce = userRecipeModel.fkIngredientIce
            recipeModel.iceQuantValue = userRecipeModel.iceQuantValue.toDouble()
            recipeModel.authorName = userRecipeModel.authorName
            recipeModel.likedByYou = userRecipeModel.likedByYou

            val mixers: ArrayList<CuratedMixersBaseModel> = ArrayList()

            val userCuratedMixersBaseModels =
                AppDatabase.getDatabase(context)?.userCuratedMixerBaseDao()?.getAll(recipeId)

            for (mixer in userCuratedMixersBaseModels!!) {
                val curatedMixer = CuratedMixersBaseModel()
                curatedMixer.id = mixer.id
                curatedMixer.mixerQuantValue = mixer.mixerQuantValue
                curatedMixer.mixerQuantMetric = mixer.mixerQuantMetric
                curatedMixer.name =
                    mixer.name/*curatedMixer.fkIngredientMixer = mixer.fkIngredientMixer*/

                val parentId = AppDatabase.getDatabase(context)?.mixersDao()
                    ?.getParentIngredientIdByName(curatedMixer.name)
                if (parentId == null) {
                    val pId = AppDatabase.getDatabase(context)?.buParentIngredientDao()
                        ?.getIngredientIdByName(curatedMixer.name)
                    if (pId != null) {
                        curatedMixer.fkIngredientMixer = pId
                    }
                } else {
                    curatedMixer.fkIngredientMixer = parentId
                }
                mixers.add(curatedMixer)
            }
            recipeModel.curatedMixersBaseModels = mixers

            val bases: ArrayList<CuratedIngredientsBaseModel> = ArrayList()

            val userCuratedIngredientsBaseModel =
                AppDatabase.getDatabase(context)?.userCuratedIngredientsBaseDao()?.getAll(recipeId)

            for (mixer in userCuratedIngredientsBaseModel!!) {
                val curatedMixer = CuratedIngredientsBaseModel()
                curatedMixer.id = mixer.id
                curatedMixer.baseQuantValue = mixer.baseQuantValue!!.toDouble()
                curatedMixer.name =
                    mixer.name/*curatedMixer.fkIngredientBase = mixer.fkIngredientBase*/
                val parentId = AppDatabase.getDatabase(context)?.ingredientsDao()
                    ?.getParentIngredientIdByName(curatedMixer.name)
                if (parentId == null) {
                    val pId = AppDatabase.getDatabase(context)?.buParentIngredientDao()
                        ?.getIngredientIdByName(curatedMixer.name)
                    if (pId != null) {
                        curatedMixer.fkIngredientBase = pId
                    }
                } else {
                    curatedMixer.fkIngredientBase = parentId
                }
                bases.add(curatedMixer)
            }
            recipeModel.curatedIngredientsBaseModels = bases

            val garnishes: ArrayList<CuratedIngredientsGarnishModel> = ArrayList()

            val userCuratedIngredientsGarnishModels =
                AppDatabase.getDatabase(context)?.userCuratedIngredientsGarnishDao()
                    ?.getAllById(recipeId)

            for (mixer in userCuratedIngredientsGarnishModels!!) {
                if (mixer.requiredExtra == 1) {
                    val curatedMixer = CuratedIngredientsGarnishModel()
                    curatedMixer.name = AppDatabase.getDatabase(context)?.garnishDao()
                        ?.getNameById(mixer.fkIngredientGarnish)
                    curatedMixer.fkIngredientGarnish = mixer.fkIngredientGarnish
                    curatedMixer.garnishQuantValue = mixer.garnishQuantValue!!.toDouble()
                    curatedMixer.garnishQuantMetric = mixer.garnishQuantMetric!!.toInt()
                    curatedMixer.requiredExtra = mixer.requiredExtra
                    garnishes.add(curatedMixer)
                }
            }
            recipeModel.curatedIngredientsGarnishModels = garnishes

            return recipeModel
        } else {
            return null
        }
    }

    fun checkQuantities(items: List<LiquorAndMixerItemModel>): Boolean {
        var isMlSelect = Config.getPrefBooleanDefTrue(Constants.isMlSelect)
        return items.any { item ->
            if (isMlSelect) {
                item.qty < 5
            } else {
                item.qty < 0.2
            }
        }
    }

    fun checkAdditionalIngredientQuantities(items: List<LiquorAndMixerItemModel>): Boolean {
        return items.all { item ->
            item.qty > 0
        }
    }

    fun isLiquorOrMixerItemInList(
        liquorItemList: ArrayList<LiquorAndMixerItemModel>, item: LiquorAndMixerItemModel
    ): Boolean {
        return liquorItemList.any { it.id == item.id }
    }

    fun isStationInList(
        liquorItemList: ArrayList<StationModel>, item: StationModel
    ): Boolean {
        return liquorItemList.any { it.ingredient == item.ingredient && it.station_name != item.station_name && it.type == item.type }
    }

    fun isStationInIngredientsList(
        liquorItemList: ArrayList<StationModel>, item: CuratedIngredientsBaseModel
    ): Boolean {
        return liquorItemList.any { it.ingredient == item.fkIngredientBase && it.type.equals("0") }
    }

    fun isStationInParentIngredientsList(
        allIds: MutableList<Int>, liquorItemList: ArrayList<StationModel>
    ): Boolean {
        for (id in allIds) {
            for (station in liquorItemList) {
                if (station.ingredient == id) {
                    return true
                }
            }
        }
        return false
    }

    fun isStationInParentIngredientsList2(
        allIds: MutableList<Int>, liquorItemList: ArrayList<StationModel>
    ): Boolean {
        for (id in allIds) {
            var matchFound = false
            for (station in liquorItemList) {
                if (station.ingredient == id) {
                    matchFound = true
                    break
                }
            }
            if (!matchFound) {
                return false
            }
        }
        return true
    }

    fun isQtyInIngredientsList(
        liquorItemList: ArrayList<StationModel>,
        item: CuratedIngredientsBaseModel,
        isIngredientsQtyAvailable: Boolean
    ): Boolean {
        val isIngredientBaseMatchedAndQuantitySufficient = liquorItemList.any {
            it.ingredient == item.fkIngredientBase && it.quentity >= item.baseQuantValue
        }

        // Return true if the above condition is met, otherwise return the value of isIngredientsQtyAvailable
        return isIngredientBaseMatchedAndQuantitySufficient
    }

    fun isQtyInMixerList(
        liquorItemList: ArrayList<StationModel>,
        item: CuratedMixersBaseModel,
        isMixerQtyAvailable: Boolean
    ): Boolean {
        val isIngredientBaseMatchedAndQuantitySufficient = liquorItemList.any {
            it.ingredient == item.fkIngredientMixer && it.quentity >= item.mixerQuantValue
        }

        // Return true if the above condition is met, otherwise return the value of isIngredientsQtyAvailable
        return isIngredientBaseMatchedAndQuantitySufficient
    }

    fun isQtyInParentChildList(
        liquorItemList: ArrayList<StationModel>, item: Int, qty: Double
    ): Boolean {
        val isIngredientBaseMatchedAndQuantitySufficient = liquorItemList.any {
            it.ingredient == item && it.quentity >= qty
        }

        // Return true if the above condition is met, otherwise return the value of isIngredientsQtyAvailable
        return isIngredientBaseMatchedAndQuantitySufficient
    }

    fun isStationInMixerList(
        liquorItemList: ArrayList<StationModel>, item: CuratedMixersBaseModel
    ): Boolean {
        return liquorItemList.any { it.ingredient == item.fkIngredientMixer && it.type.equals("1") }
    }

    fun isStationQtyInCustomList(
        liquorItemList: ArrayList<StationModel>,
        item: LiquorAndMixerItemModel,
        isQtyAvailable: Boolean,
        typeName: String
    ): Boolean {
        val isIngredientBaseMatchedAndQuantitySufficient = liquorItemList.any {
            it.ingredient == item.id && it.quentity >= item.qty && it.type.equals(typeName)
        }
        return isIngredientBaseMatchedAndQuantitySufficient
    }

    fun isStationQtyInCustomListParentCheck(
        stationItemList: ArrayList<StationModel>,
        item: LiquorAndMixerItemModel,
        parentChildMap: HashMap<Int, Int>,
        typeName: String
    ): Boolean {
        var isIngredientBaseMatchedAndQuantitySufficient = stationItemList.any {
            it.ingredient == item.id && it.quentity >= item.qty && it.type.equals(typeName)
        }

        var isMatchStationID = false

        if (!isIngredientBaseMatchedAndQuantitySufficient) {
            for ((originalId, stationId) in parentChildMap) {
                if (item.id == originalId) {
                    isMatchStationID = false
                    for (stationItem in stationItemList) {
                        if (stationItem.ingredient == stationId && stationItem.quentity >= item.qty && stationItem.type.equals(
                                typeName
                            )
                        ) {
                            isMatchStationID = true
                            isIngredientBaseMatchedAndQuantitySufficient = true
                        }
                    }
                }

            }
            if (!isMatchStationID) {
                isIngredientBaseMatchedAndQuantitySufficient = false
            }
        }
        return isIngredientBaseMatchedAndQuantitySufficient
    }

    fun getNormalizedString(text: String): String {
        var normalizedText = text.replace("'", "")
        normalizedText = Normalizer.normalize(normalizedText, Normalizer.Form.NFD)
        return normalizedText.replace(Regex("[^\\p{ASCII}]"), "")
    }

    fun normalizeRecipeModels(recipeModels: ArrayList<RecipeModel>) {
        for (recipe in recipeModels) {
            recipe.name = getNormalizedString(recipe.name)
            recipe.recipesIngredients = getNormalizedString(recipe.recipesIngredients!!)
        }
    }

    fun convertIfAlphabetical(station: StationModel): StationModel {
        val name = station.station_name
        return if (name!!.all { it.isLetter() }) {
            val number = charToNumber(name[0])
            station.station_name = number.toString()
            return station
        } else {
            station // Return the original station if it is not alphabetical
        }
    }

    // Function to convert character to number
    fun charToNumber(char: Char): Int {
        return char.uppercaseChar().code - 'A'.code + 1
    }

    fun parseMessage(message: String): List<Pair<Int, Double>> {
        val parts = message.split(",")

        val dataParts = parts.subList(2, parts.size - 1)
        if (dataParts.size % 2 != 0) {
            throw IllegalArgumentException("Data parts are not in pairs")
        }

        val result = mutableListOf<Pair<Int, Double>>()
        for (i in dataParts.indices step 2) {
            val stationName = dataParts[i].toDoubleOrNull()
            val quantity = dataParts[i + 1].toDoubleOrNull()

            if (stationName != null && quantity != null && quantity != 0.0) {
                result.add(Pair(stationName.toInt(), quantity))
            }
        }
        return result
    }

    fun getParentChain(context: Context, ids: List<Int>): List<IngredientsTable> {
        val result = mutableListOf<IngredientsTable>()
        for (id in ids) {
            getParentChainRecursive(context, id, result)
        }
        return result
    }

    private fun getParentChainRecursive(
        context: Context, id: Int, result: MutableList<IngredientsTable>
    ) {
        val ingredient = AppDatabase.getDatabase(context)?.ingredientsDao()?.getIngredientById(id)
        if (ingredient != null && !result.contains(ingredient)) {
            result.add(ingredient)
            val parentIngredient = AppDatabase.getDatabase(context)?.ingredientsDao()
                ?.getIngredientById(ingredient.parent_ingredient_id)

            if (parentIngredient != null && !result.contains(parentIngredient)) {
                result.add(parentIngredient)
            }/* if (ingredient.parent_ingredient_id != 0 && !ingredient.name.contains(
                     "flavored",
                     true
                 ) && !ingredient.name.contains(
                     "infused", true
                 )
             ) {
                 getParentChainRecursive(context, ingredient.parent_ingredient_id, result)
             }*/
        }
    }

    fun getParentMixerChain(context: Context, ids: List<Int>): List<MixersTable> {
        val result = mutableListOf<MixersTable>()
        for (id in ids) {
            getParentChainRecursiveMixer(context, id, result)
        }
        return result
    }

    private fun getParentChainRecursiveMixer(
        context: Context, id: Int, result: MutableList<MixersTable>
    ) {
        val ingredient = AppDatabase.getDatabase(context)?.mixersDao()?.getIngredientsById(id)

        if (ingredient != null && !result.contains(ingredient)) {
            result.add(ingredient)
            val parentIngredient = AppDatabase.getDatabase(context)?.mixersDao()
                ?.getIngredientsById(ingredient.parent_ingredient_id)

            if (parentIngredient != null && !result.contains(parentIngredient)) {
                result.add(parentIngredient)
            }/* if (ingredient.parent_ingredient_id != 0 && !ingredient.name.contains(
                     "flavored",
                     true
                 ) && !ingredient.name.contains(
                     "infused", true
                 )
             ) {
                 getParentChainRecursiveMixer(context, ingredient.parent_ingredient_id, result)
             }*/
        }
    }

    fun getChildChain(context: Context, ids: List<Int>): List<IngredientsTable> {
        val result = mutableListOf<IngredientsTable>()
        for (id in ids) {
            getChildChainRecursive(context, id, result)
        }
        return result
    }

    private fun getChildChainRecursive(
        context: Context, id: Int, result: MutableList<IngredientsTable>
    ) {
        val children =
            AppDatabase.getDatabase(context)?.ingredientsDao()?.getIngredientsByParentId(id)
        if (children != null) {
            for (child in children) {
                if (!result.contains(child)) {
                    result.add(child)/* if (!child.name.contains("flavored", true) && !child.name.contains(
                             "infused",
                             true
                         )
                     ) {
                         getChildChainRecursive(context, child.id, result)
                     }*/
                }
            }
        }
    }

    fun getChildChainMixer(context: Context, ids: List<Int>): List<MixersTable> {
        val result = mutableListOf<MixersTable>()
        for (id in ids) {
            getChildChainMixerRecursive(context, id, result)
        }
        return result
    }

    private fun getChildChainMixerRecursive(
        context: Context, id: Int, result: MutableList<MixersTable>
    ) {
        val children = AppDatabase.getDatabase(context)?.mixersDao()?.getIngredientsByParentId(id)
        if (children != null) {
            for (child in children) {
                if (!result.contains(child)) {
                    result.add(child)/* if (!child.name.contains("flavored", true) && !child.name.contains(
                             "infused",
                             true
                         )
                     ) {
                         getChildChainMixerRecursive(context, child.id, result)
                     }*/
                }
            }
        }
    }

    fun openFlutterCode(path: String, activity: Activity) {/*val intent = FlutterActivity
            .withCachedEngine("my_engine_id")
            .build(activity)
        activity.startActivity(intent)*/
    }

    fun openUrlInBrowser(url: String, activity: Activity) {
        val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        activity.startActivity(browserIntent)
    }

    fun openInstagramProfile(profileName: String, activity: Activity) {
        val uri = Uri.parse("http://instagram.com/$profileName")
        var intent = Intent(Intent.ACTION_VIEW, uri)

        // Check if the Instagram app is installed
        val packageManager = activity.packageManager
        try {
            // Try to open the Instagram app
            val appIntent =
                Intent(Intent.ACTION_VIEW, Uri.parse("instagram://user?username=$profileName"))
            packageManager.getPackageInfo("com.instagram.android", 0)
            intent = appIntent
        } catch (e: PackageManager.NameNotFoundException) {
            // Instagram app is not installed, will open in browser
        }
        activity.startActivity(intent)
    }

    fun mGetOZToML(quantity: String?): String {
        if (quantity == null) {
            return "0"
        }
        val qty = quantity.replace(",", ".")
        if (qty.trim().equals("", ignoreCase = true)) {
            return "0"
        }
        val f = qty.toFloat() / 29.5735f
        return String.format(Locale.getDefault(), "%.2f", f)
    }

    fun mGetMLFromRoundUp(ounces: Double): String {
//        return String.format(Locale.getDefault(), "%.2f", round(ounces))
        return String.format(Locale.getDefault(), "%.2f", ounces)
    }

    fun roundTwoDecimals(d: Double): Double {
        val twoDecimals = DecimalFormat("0.00")
        return java.lang.Double.valueOf(twoDecimals.format(d))
    }

    fun isLiquor(ingredientName: String): Boolean {
        // Define common patterns that might identify a liquor (this can be dynamic)
        val liquorPatterns = listOf(
            "Rum",
            "Vodka",
            "Whiskey",
            "Gin",
            "Tequila",
            "Brandy",
            "Cognac",
            "Scotch",
            "Absinthe",
            "Liqueur",
            "Bourbon"
        )

        // Check if the ingredient name contains any of the patterns
        return liquorPatterns.any { ingredientName.contains(it, ignoreCase = true) }
    }

    fun segregateLiquorsAndMixers(ingredientNamesList: List<String>): Pair<List<String>, List<String>> {
        return ingredientNamesList.partition { isLiquor(it) }
    }

    fun isInternetAvailable(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun getCurrentTimestamp(): String {
        val formatter = java.time.format.DateTimeFormatter.ISO_INSTANT
        return java.time.Instant.now().toString()
    }
    fun getDeviceId(context: Context): String {
        return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
    }
}
