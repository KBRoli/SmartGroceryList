package com.example.smartgrocerylist

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.smartgrocerylist.data.GroceryDbHelper

class EditItemActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context?) {
        super.attachBaseContext(newBase?.let { LocaleManager.updateContext(it) })
    }
    private lateinit var dbHelper: GroceryDbHelper
    private var itemId: Long? = null
    private var isChecked: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?)
    {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_item)

        dbHelper = GroceryDbHelper(this)

        val editName: EditText = findViewById(R.id.editTextName)
        val editQuantity: EditText = findViewById(R.id.editTextQuantity)
        val buttonSave: Button = findViewById(R.id.buttonSave)
        val buttonDelete: Button = findViewById(R.id.buttonDelete)

        // ha kaptunk adatot, akkor szerkesztés módban vagyunk
        itemId = intent.getLongExtra("item_id", -1L).takeIf { it != -1L }
        val nameExtra = intent.getStringExtra("item_name")
        val quantityExtra = intent.getStringExtra("item_quantity")
        isChecked = intent.getBooleanExtra("item_checked", false)

        if (itemId != null)
        {
            title = getString(R.string.edit_item)
            editName.setText(nameExtra)
            editQuantity.setText(quantityExtra)
            buttonDelete.visibility = Button.VISIBLE
        }
        else
        {
            title = getString(R.string.add_item)
        }

        buttonSave.setOnClickListener {
            val name = editName.text.toString().trim()
            val quantity = editQuantity.text.toString().trim().ifEmpty { null }

            if (name.isEmpty())
            {
                Toast.makeText(
                    this,
                    getString(R.string.error_name_required),
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            if (itemId == null)
            {
                dbHelper.insertItem(name, quantity)
            }
            else
            {
                dbHelper.updateItem(itemId!!, name, quantity, isChecked)
            }

            setResult(RESULT_OK)
            finish()
        }

        buttonDelete.setOnClickListener {
            itemId?.let { id ->
                dbHelper.deleteItem(id)
            }
            setResult(RESULT_OK)
            finish()
        }
    }
}
