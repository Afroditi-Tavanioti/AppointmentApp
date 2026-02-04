package com.example.appointmentapp
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.*


class HistoryAdapter(private val list: List<Appointment>) :
    RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val service: TextView = view.findViewById(R.id.tvServiceName)
            val provider: TextView = view.findViewById(R.id.tvProviderName)
            val date: TextView = view.findViewById(R.id.tvDate)
            val cost: TextView = view.findViewById(R.id.costTv)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.appointment_item, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val appt = list[position]

            //holder.service.text = appt.serviceName
            //holder.provider.text = holder.itemView.context.getString(R.string.label_provider, appt.providerName)
            val context = holder.itemView.context

            holder.service.text =
                context.getLocalizedString(appt.serviceNameKey)

            holder.provider.text =
                context.getLocalizedString(appt.providerNameKey)

            holder.date.text = holder.itemView.context.getString(R.string.label2_date, appt.date, appt.time)
            holder.cost.text = holder.itemView.context.getString(R.string.label_cost, appt.cost)
        }

        override fun getItemCount(): Int = list.size
    }