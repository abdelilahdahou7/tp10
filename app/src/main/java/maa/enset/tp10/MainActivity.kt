package maa.enset.tp10

import BankAccount
import BankAccountAdapter
import BankAccountRepository
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var bankAccountAdapter: BankAccountAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        bankAccountAdapter = BankAccountAdapter(emptyList())
        recyclerView.adapter = bankAccountAdapter

        fetchBankAccounts()
    }

    private fun fetchBankAccounts() {
        BankAccountRepository.bankAccountService.getAccounts().enqueue(object : Callback<List<BankAccount>> {
            override fun onResponse(call: Call<List<BankAccount>>, response: Response<List<BankAccount>>) {
                if (response.isSuccessful) {
                    response.body()?.let {
                        bankAccountAdapter.updateAccounts(it)
                    }
                } else {
                    Toast.makeText(this@MainActivity, "Failed to load accounts", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<BankAccount>>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
