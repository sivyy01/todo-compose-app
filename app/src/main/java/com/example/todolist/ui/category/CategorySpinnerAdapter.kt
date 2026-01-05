package com.example.todolist.ui.category

import android.R
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.example.todolist.data.CategoryEntity  // ← обязательно добавь этот импорт

class CategorySpinnerAdapter(
    context: Context,
    private val categories: List<CategoryEntity>
) : ArrayAdapter<CategoryEntity>(context, R.layout.simple_spinner_item, categories) {

    init {
        setDropDownViewResource(R.layout.simple_spinner_dropdown_item)
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.simple_spinner_item, parent, false)
        val textView = view.findViewById<TextView>(R.id.text1)
        textView.text = categories[position].name
        textView.setTextColor(categories[position].color)
        return view
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.simple_spinner_dropdown_item, parent, false)
        val textView = view.findViewById<TextView>(R.id.text1)
        textView.text = categories[position].name
        textView.setTextColor(categories[position].color)
        return view
    }
}
