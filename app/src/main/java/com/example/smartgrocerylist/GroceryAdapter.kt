package com.example.smartgrocerylist

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.smartgrocerylist.data.GroceryItem
import com.example.smartgrocerylist.R

class GroceryAdapter(
    private var items: List<GroceryItem>,
    private val onItemClick: (GroceryItem) -> Unit,
    private val onCheckedChange: (GroceryItem, Boolean) -> Unit
) : RecyclerView.Adapter<GroceryAdapter.ItemViewHolder>()
{

    inner class ItemViewHolder(view: View) : RecyclerView.ViewHolder(view)
    {
        val checkBox: CheckBox = view.findViewById(R.id.checkBoxItem)
        val textName: TextView = view.findViewById(R.id.textName)
        val textQuantity: TextView = view.findViewById(R.id.textQuantity)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder
    {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_row, parent, false)
        return ItemViewHolder(view)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int)
    {
        val item = items[position]
        holder.textName.text = item.name
        holder.textQuantity.text = item.quantity ?: ""
        holder.checkBox.isChecked = item.isChecked

        holder.itemView.setOnClickListener { onItemClick(item) }

        holder.checkBox.setOnCheckedChangeListener(null)
        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            onCheckedChange(item, isChecked)
        }
    }

    fun updateData(newItems: List<GroceryItem>)
    {
        items = newItems
        notifyDataSetChanged()
    }
}
