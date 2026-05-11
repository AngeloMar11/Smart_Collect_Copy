package com.collection_app.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.collection_app.R
import com.collection_app.data.model.Task
import com.collection_app.databinding.ItemActividadBinding
import com.collection_app.utils.toCurrency

/**
 * Adaptador para la lista de tareas del dashboard.
 * Usa ListAdapter con DiffUtil para actualizaciones eficientes.
 *
 * @param onItemClick Callback cuando se presiona una tarea
 */
class TaskAdapter(
    private val onItemClick: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemActividadBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(
        private val binding: ItemActividadBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            binding.apply {
                // Nombre y detalle
                tvActividadNombre.text = task.name
                tvActividadDetalle.text = task.detail

                // Monto formateado
                tvActividadMonto.text = task.amount.toCurrency()

                // Ícono dinámico según el tipo y color
                when (task.type) {
                    Task.TYPE_INDUSTRIAL -> {
                        ivTipoIcon.setImageResource(R.drawable.ic_industrial)
                        flIconContainer.backgroundTintList = root.context.getColorStateList(R.color.dashboard_avatar_bg)
                        ivTipoIcon.imageTintList = root.context.getColorStateList(R.color.primary)
                    }
                    Task.TYPE_PERSON -> {
                        ivTipoIcon.setImageResource(R.drawable.ic_persona)
                        flIconContainer.backgroundTintList = root.context.getColorStateList(R.color.dashboard_avatar_bg)
                        ivTipoIcon.imageTintList = root.context.getColorStateList(R.color.primary)
                    }
                    Task.TYPE_STORE -> {
                        ivTipoIcon.setImageResource(R.drawable.ic_tienda)
                        flIconContainer.backgroundTintList = root.context.getColorStateList(R.color.dashboard_avatar_bg)
                        ivTipoIcon.imageTintList = root.context.getColorStateList(R.color.primary)
                    }
                    Task.TYPE_WORKSHOP -> {
                        ivTipoIcon.setImageResource(R.drawable.ic_taller)
                        flIconContainer.backgroundTintList = root.context.getColorStateList(R.color.dashboard_avatar_bg)
                        ivTipoIcon.imageTintList = root.context.getColorStateList(R.color.primary)
                    }
                    else -> {
                        ivTipoIcon.setImageResource(R.drawable.ic_truck_logo)
                        flIconContainer.backgroundTintList = root.context.getColorStateList(R.color.dashboard_avatar_bg)
                        ivTipoIcon.imageTintList = root.context.getColorStateList(R.color.primary)
                    }
                }

                // Ícono de detalle (reloj para citas, pin para ubicaciones)
                if (task.detail.contains("AM") || task.detail.contains("PM") || task.type == Task.TYPE_PERSON) {
                    ivDetalleIcon.setImageResource(R.drawable.ic_clock)
                } else {
                    ivDetalleIcon.setImageResource(R.drawable.ic_location_pin)
                }

                // Badge de estado
                when (task.status) {
                    Task.STATUS_PENDING -> {
                        tvBadgeEstado.text = itemView.context.getString(R.string.actividad_estado_pendiente)
                        tvBadgeEstado.setBackgroundResource(R.drawable.bg_badge_pendiente)
                        tvBadgeEstado.setTextColor(
                            itemView.context.getColor(R.color.actividad_badge_pendiente_text)
                        )
                    }
                    Task.STATUS_COMPLETED -> {
                        tvBadgeEstado.text = itemView.context.getString(R.string.actividad_estado_completado)
                        tvBadgeEstado.setBackgroundResource(R.drawable.bg_badge_completado)
                        tvBadgeEstado.setTextColor(
                            itemView.context.getColor(R.color.actividad_badge_completado_text)
                        )
                    }
                }

                // Click listener
                root.setOnClickListener { onItemClick(task) }
            }
        }
    }

    class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem == newItem
        }
    }
}
