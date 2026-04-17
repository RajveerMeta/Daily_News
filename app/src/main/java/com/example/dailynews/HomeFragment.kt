package com.example.dailynews

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.example.dailynews.databinding.FragmentHomeBinding
import com.example.dailynews.ui.viewmodel.NewsViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var newsAdapter: NewsAdapter
    private lateinit var sliderAdapter: SliderAdapter
    private val viewModel: NewsViewModel by viewModels()

    private val sliderHandler = Handler(Looper.getMainLooper())
    private var currentPage = 0

    private val sliderRunnable = object : Runnable {
        override fun run() {
            if (_binding != null && sliderAdapter.itemCount > 0) {
                currentPage = (currentPage + 1) % sliderAdapter.itemCount
                binding.viewPagerSlider.setCurrentItem(currentPage, true)
                sliderHandler.postDelayed(this, 3000)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSlider()
        setupRecyclerView()
        observeViewModel()
    }

    private fun setupSlider() {
        val sliderItems = listOf(
            SliderItem(R.drawable.ai_img, "Breaking: AI Technology Advances"),
            SliderItem(R.drawable.apple_img, "Apple Announces New Products"),
            SliderItem(R.drawable.tesla_img, "Tesla Launches New Electric Car"),
            SliderItem(R.drawable.ai_img, "Tech Industry Reports Record Growth"),
            SliderItem(R.drawable.apple_img, "Innovation in Mobile Technology")
        )

        sliderAdapter = SliderAdapter(sliderItems)
        binding.viewPagerSlider.adapter = sliderAdapter
        binding.viewPagerSlider.offscreenPageLimit = 1

        binding.viewPagerSlider.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                currentPage = position
            }
        })

        startAutoSlide()
    }

    private fun setupRecyclerView() {
        newsAdapter = NewsAdapter(emptyList())
        binding.recyclerViewNews.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = newsAdapter
            setHasFixedSize(true)
        }
    }

    private fun observeViewModel() {
        viewModel.articles.observe(viewLifecycleOwner) { articles ->
            if (articles.isNotEmpty()) {
                newsAdapter.updateArticles(articles)
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), "Error: $it", Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }
    }

    private fun startAutoSlide() {
        sliderHandler.removeCallbacks(sliderRunnable)
        sliderHandler.postDelayed(sliderRunnable, 3000)
    }

    private fun stopAutoSlide() {
        sliderHandler.removeCallbacks(sliderRunnable)
    }

    override fun onResume() {
        super.onResume()
        startAutoSlide()
    }

    override fun onPause() {
        super.onPause()
        stopAutoSlide()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        stopAutoSlide()
        _binding = null
    }
}
