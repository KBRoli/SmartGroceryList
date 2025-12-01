package com.example.smartgrocerylist

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.smartgrocerylist.data.GroceryDbHelper
import com.example.smartgrocerylist.data.GroceryItem
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity()
{

    override fun attachBaseContext(newBase: Context?)
    {
        super.attachBaseContext(newBase?.let { LocaleManager.updateContext(it) })
    }

    private lateinit var dbHelper: GroceryDbHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: GroceryAdapter

    private val editItemLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { loadItems() }

    override fun onCreate(savedInstanceState: Bundle?)
    {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar: androidx.appcompat.widget.Toolbar = findViewById(R.id.topAppBar)
        setSupportActionBar(toolbar)

        title = getString(R.string.title_main)

        dbHelper = GroceryDbHelper(this)

        val buttonHu: Button = findViewById(R.id.buttonLangHu)
        val buttonEn: Button = findViewById(R.id.buttonLangEn)

        buttonHu.setOnClickListener {
            LocaleManager.setNewLocale(this, "hu")
            recreate()
        }

        buttonEn.setOnClickListener {
            LocaleManager.setNewLocale(this, "en")
            recreate()
        }

        recyclerView = findViewById(R.id.recyclerViewItems)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = GroceryAdapter(
            items = emptyList(),
            onItemClick = { item -> openEditItem(item) },
            onCheckedChange = { item, isChecked ->
                dbHelper.setItemChecked(item.id, isChecked)
            }
        )

        recyclerView.adapter = adapter

        val fabAdd: FloatingActionButton = findViewById(R.id.fabAdd)
        fabAdd.setOnClickListener {
            val intent = Intent(this, EditItemActivity::class.java)
            editItemLauncher.launch(intent)
        }

        loadItems()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId)
        {
            R.id.action_delete_checked -> {
                dbHelper.writableDatabase.execSQL("DELETE FROM items WHERE is_checked = 1")
                loadItems()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun openEditItem(item: GroceryItem)
    {
        val intent = Intent(this, EditItemActivity::class.java).apply {
            putExtra("item_id", item.id)
            putExtra("item_name", item.name)
            putExtra("item_quantity", item.quantity)
            putExtra("item_checked", item.isChecked)
        }
        editItemLauncher.launch(intent)
    }

    private fun loadItems()
    {
        val items = dbHelper.getAllItems()
        adapter.updateData(items)
    }

    override fun onResume()
    {
        super.onResume()
        loadItems()
    }
}
