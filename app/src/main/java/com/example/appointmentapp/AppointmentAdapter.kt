package com.example.appointmentapp
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AppointmentAdapter(
    private var appointments: List<Appointment>,
    private val onItemClick: (Appointment) -> Unit
) : RecyclerView.Adapter<AppointmentAdapter.AppointmentViewHolder>() {

    inner class AppointmentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val serviceTv: TextView = itemView.findViewById(R.id.tvServiceName)
        val providerTv: TextView = itemView.findViewById(R.id.tvProviderName)
        val dateTv: TextView = itemView.findViewById(R.id.tvDate)
        val timeTv: TextView = itemView.findViewById(R.id.tvTime)

        val notesTv: TextView = itemView.findViewById(R.id.notesTv)
        val costTv: TextView = itemView.findViewById(R.id.costTv)
         val statusTv: TextView = itemView.findViewById(R.id.tvStatus)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppointmentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.appointment_item, parent, false)
        return AppointmentViewHolder(view)


    }

    override fun onBindViewHolder(holder: AppointmentViewHolder, position: Int) {
        val appointment = appointments[position]
        val context = holder.itemView.context

        holder.serviceTv.text =
            context.getLocalizedString(appointment.serviceNameKey)

        holder.providerTv.text =
            context.getLocalizedString(appointment.providerNameKey)


        holder.dateTv.text = appointment.date
        holder.timeTv.text = appointment.time
        holder.costTv.text =  "${appointment.cost}€"
        holder.notesTv.text = appointment.notes
        holder.statusTv.text = appointment.status

        holder.itemView.setOnClickListener {
            onItemClick(appointment)
        }
    }

    override fun getItemCount() = appointments.size

    fun updateList(newList: List<Appointment>) {
        appointments = newList
        notifyDataSetChanged()
    }
}
