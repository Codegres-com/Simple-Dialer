package com.simplemobiletools.dialer.activities

import android.app.AlertDialog
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.telecom.TelecomManager
import android.widget.EditText
import com.simplemobiletools.commons.extensions.viewBinding
import com.simplemobiletools.commons.helpers.NavigationIcon
import com.simplemobiletools.dialer.R
import com.simplemobiletools.dialer.adapters.SOSContactsAdapter
import com.simplemobiletools.dialer.databinding.ActivitySosBinding
import com.simplemobiletools.dialer.helpers.Config
import com.simplemobiletools.dialer.helpers.ConferenceCallManager
import com.simplemobiletools.dialer.models.SOSContact
import java.util.UUID

class SOSActivity : SimpleActivity() {
    private val binding by viewBinding(ActivitySosBinding::inflate)
    private lateinit var config: Config

    override fun onCreate(savedInstanceState: Bundle?) {
        isMaterialActivity = true
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setupToolbar(binding.sosToolbar, NavigationIcon.Arrow)
        config = Config.newInstance(this)

        binding.sosCallButton.setOnClickListener {
            val sosContacts = config.getSOSContacts()
            if (sosContacts.isNotEmpty()) {
                initiateConferenceCall(sosContacts)
            }
        }

        binding.sosAddButton.setOnClickListener {
            showAddSOSContactDialog()
        }
    }

    override fun onResume() {
        super.onResume()
        setupToolbar(binding.sosToolbar, NavigationIcon.Arrow)
        updateSOSContacts()
    }

    private fun updateSOSContacts() {
        val sosContacts = config.getSOSContacts()
        val adapter = SOSContactsAdapter(this, sosContacts,
            editCallback = { contact ->
                showEditSOSContactDialog(contact)
            },
            deleteCallback = { contact ->
                deleteContact(contact)
            }
        )
        binding.sosList.adapter = adapter
    }

    private fun initiateConferenceCall(contacts: List<SOSContact>) {
        ConferenceCallManager.start(this, contacts)
    }

    private fun showAddSOSContactDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_sos_contact, null)
        val nameEditText = dialogView.findViewById<EditText>(R.id.sos_contact_name)
        val numberEditText = dialogView.findViewById<EditText>(R.id.sos_contact_number)

        AlertDialog.Builder(this)
            .setTitle(R.string.add_sos_contact)
            .setView(dialogView)
            .setPositiveButton(R.string.ok) { _, _ ->
                val name = nameEditText.text.toString()
                val number = numberEditText.text.toString()
                if (name.isNotEmpty() && number.isNotEmpty()) {
                    val newContact = SOSContact(UUID.randomUUID().toString(), name, number)
                    val sosContacts = config.getSOSContacts()
                    sosContacts.add(newContact)
                    config.saveSOSContacts(sosContacts)
                    updateSOSContacts()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showEditSOSContactDialog(contact: SOSContact) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_sos_contact, null)
        val nameEditText = dialogView.findViewById<EditText>(R.id.sos_contact_name)
        val numberEditText = dialogView.findViewById<EditText>(R.id.sos_contact_number)
        nameEditText.setText(contact.name)
        numberEditText.setText(contact.number)

        AlertDialog.Builder(this)
            .setTitle(R.string.edit_sos_contact)
            .setView(dialogView)
            .setPositiveButton(R.string.ok) { _, _ ->
                val name = nameEditText.text.toString()
                val number = numberEditText.text.toString()
                if (name.isNotEmpty() && number.isNotEmpty()) {
                    val newContact = contact.copy(name = name, number = number)
                    val sosContacts = config.getSOSContacts()
                    val index = sosContacts.indexOfFirst { it.id == contact.id }
                    if (index != -1) {
                        sosContacts[index] = newContact
                        config.saveSOSContacts(sosContacts)
                        updateSOSContacts()
                    }
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun deleteContact(contact: SOSContact) {
        val sosContacts = config.getSOSContacts()
        val index = sosContacts.indexOfFirst { it.id == contact.id }
        if (index != -1) {
            sosContacts.removeAt(index)
            config.saveSOSContacts(sosContacts)
            updateSOSContacts()
        }
    }
}
