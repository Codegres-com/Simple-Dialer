package com.simplemobiletools.dialer.adapters

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.simplemobiletools.dialer.R
import com.simplemobiletools.dialer.databinding.ItemSosContactBinding
import com.simplemobiletools.dialer.models.SOSContact

class SOSContactsAdapter(
    private val activity: Activity,
    private val contacts: MutableList<SOSContact>,
    private val editCallback: (SOSContact) -> Unit,
    private val deleteCallback: (SOSContact) -> Unit
) :
    RecyclerView.Adapter<SOSContactsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ItemSosContactBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val contact = contacts[position]
        holder.bind(contact)
    }

    override fun getItemCount() = contacts.size

    inner class ViewHolder(private val binding: ItemSosContactBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(contact: SOSContact) {
            binding.sosContactName.text = contact.name
            binding.sosContactNumber.text = contact.number
            binding.root.setOnLongClickListener {
                showPopupMenu(it, contact)
                true
            }
        }
    }

    private fun showPopupMenu(view: View, contact: SOSContact) {
        val popupMenu = PopupMenu(activity, view)
        popupMenu.inflate(R.menu.menu_sos_contact)
        popupMenu.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.edit -> {
                    editCallback(contact)
                    true
                }
                R.id.delete -> {
                    deleteCallback(contact)
                    true
                }
                else -> false
            }
        }
        popupMenu.show()
    }
}
