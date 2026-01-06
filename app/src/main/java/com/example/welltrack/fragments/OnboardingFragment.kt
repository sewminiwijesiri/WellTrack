package com.example.welltrack.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.welltrack.R
import com.example.welltrack.data.DataManager
import com.example.welltrack.databinding.FragmentOnboardingBinding
import com.example.welltrack.databinding.ItemOnboardingPageBinding
import com.google.android.material.tabs.TabLayoutMediator

/**
 * OnboardingFragment displays updated onboarding screens with ViewPager2
 */
class OnboardingFragment : Fragment() {
    
    private var _binding: FragmentOnboardingBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var dataManager: DataManager
    private lateinit var onboardingAdapter: OnboardingAdapter
    
    data class OnboardingPage(
        val title: String,
        val description: String,
        val imageResource: Int,
        val backgroundColor: String,
        val primaryColor: String
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        dataManager = DataManager(requireContext())
        
        setupViewPager()
        setupButtonListeners()
    }
    
    private fun setupViewPager() {
        val pages = listOf(
            OnboardingPage(
                "Empower your body\nwith fitness",
                "Start your journey towards a healthier, stronger you. Track your workouts and see your progress in real-time.",
                R.drawable.onboarding1,
                "#EADDCF",
                "#5D4037"
            ),
            OnboardingPage(
                "Find your inner\npeace & balance",
                "Discover tranquility through guided meditation and yoga. Achieve mental clarity and emotional resilience every day.",
                R.drawable.onboarding2,
                "#FAEBDD",
                "#D81B60"
            ),
            OnboardingPage(
                "Build strength\nevery single day",
                "Consistency is key. Set your goals, build powerful habits, and witness the transformation of your mind and body.",
                R.drawable.onboarding3,
                "#F1E9DA",
                "#263238"
            )
        )
        
        onboardingAdapter = OnboardingAdapter(pages)
        binding.viewPagerOnboarding.adapter = onboardingAdapter
        
        binding.viewPagerOnboarding.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                
                // Update bottom button text
                if (position == pages.size - 1) {
                    binding.buttonNext.text = "GET STARTED"
                } else {
                    binding.buttonNext.text = "NEXT"
                }
                
                // Update entire screen background
                val bgColor = android.graphics.Color.parseColor(pages[position].backgroundColor)
                binding.root.setBackgroundColor(bgColor)
                
                // Update button and text colors to match the theme
                val primaryColor = android.graphics.Color.parseColor(pages[position].primaryColor)
                binding.buttonSkip.setTextColor(primaryColor)
                binding.buttonNext.backgroundTintList = android.content.res.ColorStateList.valueOf(primaryColor)
            }
        })
    }
    
    private fun setupButtonListeners() {
        binding.buttonNext.setOnClickListener {
            val currentItem = binding.viewPagerOnboarding.currentItem
            if (currentItem < onboardingAdapter.itemCount - 1) {
                binding.viewPagerOnboarding.currentItem = currentItem + 1
            } else {
                completeOnboarding()
            }
        }
        
        binding.buttonSkip.setOnClickListener {
            completeOnboarding()
        }
    }
    
    private fun completeOnboarding() {
        dataManager.setOnboardingCompleted(true)
        findNavController().navigate(R.id.action_onboarding_to_login)
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    
    inner class OnboardingAdapter(private val pages: List<OnboardingPage>) :
        RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder>() {
        
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OnboardingViewHolder {
            val binding = ItemOnboardingPageBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return OnboardingViewHolder(binding)
        }
        
        override fun onBindViewHolder(holder: OnboardingViewHolder, position: Int) {
            holder.bind(pages[position])
        }
        
        override fun getItemCount() = pages.size
        
        inner class OnboardingViewHolder(private val binding: ItemOnboardingPageBinding) :
            RecyclerView.ViewHolder(binding.root) {
            
            fun bind(page: OnboardingPage) {
                binding.textViewTitle.text = page.title
                binding.textViewDescription.text = page.description
                binding.imageViewIllustration.setImageResource(page.imageResource)
                // The root background is handled by the ViewPager listener to avoid flickering, 
                // but we set it here too for consistency during scroll
                binding.root.setBackgroundColor(android.graphics.Color.parseColor(page.backgroundColor))
            }
        }
    }
}
