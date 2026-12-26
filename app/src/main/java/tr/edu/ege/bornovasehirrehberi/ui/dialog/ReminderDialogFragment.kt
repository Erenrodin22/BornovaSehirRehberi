package tr.edu.ege.bornovasehirrehberi.ui.dialog

import android.app.Dialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import tr.edu.ege.bornovasehirrehberi.service.EventReminderScheduler

/**
 * Hafta 6 (DialogFragment & AlertDialog.Builder) + Hafta 13 (AlarmManager):
 * Dersteki DatePickerFragment yaklaşımına uygun olarak AlertDialog'u DialogFragment içine sarar.
 * Böylece ekran döndürüldüğünde (rotation) açık olan diyalog kaybolmaz veya çökmez.
 */
class ReminderDialogFragment : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val placeId = requireArguments().getLong(ARG_PLACE_ID)
        val placeTitle = requireArguments().getString(ARG_PLACE_TITLE).orEmpty()
        val placeCategory = requireArguments().getString(ARG_PLACE_CATEGORY).orEmpty()
        val placeAddress = requireArguments().getString(ARG_PLACE_ADDRESS).orEmpty()

        val options = arrayOf(
            "10 Saniye Sonra (Canlı Sunum Demosu)",
            "15 Dakika Sonra",
            "1 Saat Sonra",
            "Yarın Bu Saatte (24 Saat)"
        )
        val delaysMillis = longArrayOf(
            10_000L,
            15 * 60_000L,
            60 * 60_000L,
            24 * 60 * 60_000L
        )

        return AlertDialog.Builder(requireContext())
            .setTitle("Etkinlik / Ziyaret Hatırlatıcısı")
            .setItems(options) { _, which ->
                EventReminderScheduler.scheduleReminder(
                    context = requireContext(),
                    placeId = placeId,
                    placeTitle = placeTitle,
                    placeCategory = placeCategory,
                    placeAddress = placeAddress,
                    delayMillis = delaysMillis[which]
                )
                Toast.makeText(
                    requireContext(),
                    "Hatırlatıcı kuruldu: ${options[which]}",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("İptal", null)
            .create()
    }

    companion object {
        private const val ARG_PLACE_ID = "arg_place_id"
        private const val ARG_PLACE_TITLE = "arg_place_title"
        private const val ARG_PLACE_CATEGORY = "arg_place_category"
        private const val ARG_PLACE_ADDRESS = "arg_place_address"

        fun newInstance(
            placeId: Long,
            placeTitle: String,
            placeCategory: String,
            placeAddress: String
        ): ReminderDialogFragment {
            return ReminderDialogFragment().apply {
                arguments = bundleOf(
                    ARG_PLACE_ID to placeId,
                    ARG_PLACE_TITLE to placeTitle,
                    ARG_PLACE_CATEGORY to placeCategory,
                    ARG_PLACE_ADDRESS to placeAddress
                )
            }
        }
    }
}
