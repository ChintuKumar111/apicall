package com.example.apicall.Activity

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.apicall.Activity.UserModels.User
import com.example.apicall.Activity.UserModels.UserResponse
import com.example.apicall.R
import com.example.apicall.databinding.ActivityMainBinding
import com.yourpackage.network.RetrofitClient
import kotlinx.coroutines.launch
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.Uri
import android.os.Build
import android.widget.Toast

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // calling helper function

        fetchUserProfile()
        isNetworkAvailable()
        observeNetwork()

        binding.shotsTab.setOnClickListener {
            // Highlight shotsTab
            val background = binding.shotsTab.background as GradientDrawable
            background.setColor(Color.parseColor("#698789EF"))
            (binding.shotsTab.getChildAt(0) as TextView).setTextColor(Color.WHITE)

            // Reset collectionTab
            val backgroundTwo = binding.collectionTab.background as GradientDrawable
            backgroundTwo.setColor(Color.parseColor("#EDEBEB"))
            (binding.collectionTab.getChildAt(0) as TextView).setTextColor(Color.BLACK)
        }

        binding.collectionTab.setOnClickListener {
            // Highlight collectionTab
            val background = binding.collectionTab.background as GradientDrawable
            background.setColor(Color.parseColor("#698789EF"))
            (binding.collectionTab.getChildAt(0) as TextView).setTextColor(Color.WHITE)

            // Reset shotsTab
            val backgroundTwo = binding.shotsTab.background as GradientDrawable
            backgroundTwo.setColor(Color.parseColor("#EDEBEB"))
            (binding.shotsTab.getChildAt(0) as TextView).setTextColor(Color.BLACK)
        }

    }


    // Helper function to open URL in browser
    private fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW)
        intent.data = Uri.parse(url)
        startActivity(intent)
    }
    private fun fetchUserProfile() {
        if (!isNetworkAvailable()) {
            Toast.makeText(this, "No internet connection!", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val response = RetrofitClient.api.getUserProfile()
            if (response.isSuccessful) {
                response.body()?.user?.let { showUserData(it)

                }

            } else {
                Toast.makeText(this@MainActivity, "Failed to fetch data!", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun showUserData(user: User) {

        // Profile name
        binding.profileNameTxt.text = user.name
        binding.userNameTopTxt.text = user.name

        // Address
        binding.addressTxt.text = "${user.location.city}, ${user.location.country}"

        // Followers & Following
        binding.countFollower.text = user.statistics.followers.toString()
        binding.countFollowing.text = user.statistics.following.toString()

        // Shots & Collections
        binding.shotCountTxt.text = user.statistics.activity.shots.toString()
        binding.collectionCount.text = user.statistics.activity.collections.toString()

        // Profile Image
        Glide.with(this)
            .load(user.avatar)
            .placeholder(R.drawable.loading)
            .into(binding.imgProfile)

        //  Social icons clickable
        binding.imgWebIcon.setOnClickListener { openUrl(user.social.website) }

        val instagramProfile = user.social.profiles.find { it.platform.equals("Instagram", true) }
        instagramProfile?.let { profile ->
            binding.imgInstagramIcon.setOnClickListener { openUrl(profile.url) }
        }

        val facebookProfile = user.social.profiles.find { it.platform.equals("Facebook", true) }
        facebookProfile?.let { profile ->
            binding.imgFaceBookIcon.setOnClickListener { openUrl(profile.url) }
        }
    }



    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
            return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
        } else {
            val networkInfo = connectivityManager.activeNetworkInfo
            return networkInfo != null && networkInfo.isConnected
        }
    }
    private fun observeNetwork() {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val networkRequest = NetworkRequest.Builder().build()

        connectivityManager.registerNetworkCallback(networkRequest,
            object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    runOnUiThread {
                        fetchUserProfile()
                    }
                }

                override fun onLost(network: Network) {
                    runOnUiThread {
                        Toast.makeText(this@MainActivity, "No internet connection!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }






}
