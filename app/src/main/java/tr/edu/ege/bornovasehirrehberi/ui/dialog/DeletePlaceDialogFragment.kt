package tr.edu.ege.bornovasehirrehberi.ui.dialog

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult

/**
 * Hafta 6 (DialogFragment & İki Fragment Arası Veri Aktarımı):
 * Kullanıcının kendi eklediği bir mekanı silmeden önce onay alan ve sonucu FragmentResult API
 * ile SavedPlacesFragment'a döndüren ekran döndürmeye dayanıklı diyalog sınıfı.
 */
class DeletePlaceDialogFragment : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val placeId = requireArguments().getLong(ARG_PLACE_ID)
        val placeTitle = requireArguments().getString(ARG_PLACE_TITLE).orEmpty()

        return AlertDialog.Builder(requireContext())
            .setTitle("Mekanı Sil")
            .setMessage("\"$placeTitle\" kaydını rehberden kalıcı olarak silmek istediğinize emin misiniz?")
            .setPositiveButton("Evet, Sil") { _, _ ->
                setFragmentResult(
                    REQUEST_KEY_DELETE,
                    bundleOf(BUNDLE_KEY_PLACE_ID to placeId)
                )
            }
            .setNegativeButton("Vazgeç", null)
            .create()
    }

    companion object {
        const val REQUEST_KEY_DELETE = "request_delete_place"
        const val BUNDLE_KEY_PLACE_ID = "bundle_place_id"
        private const val ARG_PLACE_ID = "arg_place_id"
        private const val ARG_PLACE_TITLE = "arg_place_title"

        fun newInstance(placeId: Long, placeTitle: String): DeletePlaceDialogFragment {
            return DeletePlaceDialogFragment().apply {
                arguments = bundleOf(
                    ARG_PLACE_ID to placeId,
                    ARG_PLACE_TITLE to placeTitle
                )
            }
        }
    }
}
