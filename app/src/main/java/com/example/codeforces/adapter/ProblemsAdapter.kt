package com.example.codeforces.adapter

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.browser.customtabs.CustomTabsIntent
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.codeforces.R
import com.example.codeforces.models.Problem
import com.example.codeforces.models.ProblemStatistics

class ProblemsAdapter(
    private var list: List<Problem>,
    private var statistics: List<ProblemStatistics>
) : RecyclerView.Adapter<ProblemsAdapter.ProblemViewHolder>() {

    private var solvedMap: Map<Pair<Int?, String?>, Int> =
        statistics.associateBy({ it.contestId to it.index }, { it.solvedCount })

    inner class ProblemViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.textTitle)
        val index: TextView = view.findViewById(R.id.textIndex)
        val rating: TextView = view.findViewById(R.id.textRating)
        val tags: TextView = view.findViewById(R.id.textTags)
        val solved: TextView = view.findViewById(R.id.textSolved)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProblemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.problem_item, parent, false)
        return ProblemViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProblemViewHolder, position: Int) {
        val item = list[position]

        holder.title.text = item.name
        holder.index.text = "Index: ${item.index}"
        holder.tags.text = "Tags: ${item.tags.joinToString(", ")}"
        holder.rating.text =
            if ((item.rating ?: 0) > 0) "Rating: ${item.rating}" else "Unrated"

        val solvedCount = solvedMap[item.contestId to item.index] ?: 0
        holder.solved.text = "Solved by: $solvedCount users"

        holder.itemView.setOnClickListener {
            val url =
                "https://codeforces.com/problemset/problem/${item.contestId}/${item.index}"
            val customTabsIntent = CustomTabsIntent.Builder().build()
            customTabsIntent.launchUrl(holder.itemView.context, Uri.parse(url))
        }
    }

    override fun getItemCount(): Int = list.size

    /**
     * Efficiently updates the list with smooth transitions
     */
    fun updateList(newList: List<Problem>, newStatistics: List<ProblemStatistics>? = null) {
        val diffResult = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = list.size
            override fun getNewListSize() = newList.size

            override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                return list[oldItemPosition].contestId == newList[newItemPosition].contestId &&
                        list[oldItemPosition].index == newList[newItemPosition].index
            }

            override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                return list[oldItemPosition] == newList[newItemPosition]
            }
        })

        list = newList
        newStatistics?.let {
            statistics = it
            solvedMap = statistics.associateBy({ it.contestId to it.index }, { it.solvedCount })
        }

        diffResult.dispatchUpdatesTo(this)
    }
}
