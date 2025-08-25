package com.example.techtrek

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SavedCoursesAdapter(
    private var courseList: MutableList<Course>,
    private val onOpenClick: (Course) -> Unit,
    private val onDeleteClick: (Course) -> Unit,
    private val onFavoriteClick: (Course) -> Unit
) : RecyclerView.Adapter<SavedCoursesAdapter.CourseViewHolder>() {

    inner class CourseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvDesc: TextView = itemView.findViewById(R.id.tvDesc)
        val ivFavorite: ImageView = itemView.findViewById(R.id.ivFavorite)
        val btnOpen: Button = itemView.findViewById(R.id.btnOpen)
        val ivDelete: ImageView = itemView.findViewById(R.id.ivDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_saved_course, parent, false)
        return CourseViewHolder(view)
    }

    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        val course = courseList[position]

        holder.tvTitle.text = course.title
        holder.tvDesc.text = course.subtitle   // ✅ fixed

        holder.ivFavorite.setImageResource(
            if (course.isFavorite) R.drawable.ic_heart_filled else R.drawable.ic_heart
        )

        holder.btnOpen.setOnClickListener { onOpenClick(course) }
        holder.ivDelete.setOnClickListener { onDeleteClick(course) }
        holder.ivFavorite.setOnClickListener {
            course.isFavorite = !course.isFavorite
            notifyItemChanged(position)
            onFavoriteClick(course)
        }
    }


    override fun getItemCount(): Int = courseList.size

    fun updateList(newList: MutableList<Course>) {
        courseList = newList
        notifyDataSetChanged()
    }
}
