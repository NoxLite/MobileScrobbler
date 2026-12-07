package com.example.studyapplication

import android.Manifest
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.text.InputType
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class AccountFragment : Fragment(R.layout.fragment_account) {
    private lateinit var accountImage: ShapeableImageView
    private lateinit var accountName: TextView
    private lateinit var changeNameButton: MaterialButton
    private lateinit var settingsButton: MaterialButton
    private lateinit var makePhotoButton: MaterialButton
    private lateinit var chooseFileButton: MaterialButton

    private var pendingPhotoUri: Uri? = null

    private val requestMediaPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        if (hasMediaImagesPermission()) {
            openMediaStoreGalleryDialog()
        } else {
            handlePermissionDenied(
                permissions = requiredMediaPermissions(),
                rationaleMessage = "Нужен доступ к изображениям, чтобы выбрать фото из галереи."
            )
        }
    }

    private val requestCameraPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        if (hasCameraPermissions()) {
            launchCameraWithMediaStore()
        } else {
            handlePermissionDenied(
                permissions = requiredCameraPermissions(),
                rationaleMessage = "Нужен доступ к камере, чтобы сделать фото профиля."
            )
        }
    }

    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val photoUri = pendingPhotoUri
        pendingPhotoUri = null

        if (success && photoUri != null) {
            saveAndDisplayAvatar(photoUri)
        } else if (photoUri != null) {
            runCatching {
                requireContext().contentResolver.delete(photoUri, null, null)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingPhotoUri = savedInstanceState?.getString(STATE_PENDING_PHOTO_URI)?.let(Uri::parse)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        pendingPhotoUri?.let { uri ->
            outState.putString(STATE_PENDING_PHOTO_URI, uri.toString())
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        accountImage = view.findViewById(R.id.account_image)
        accountName = view.findViewById(R.id.account_name)
        changeNameButton = view.findViewById(R.id.button_change_name)
        settingsButton = view.findViewById(R.id.button_setting)
        makePhotoButton = view.findViewById(R.id.button_make_photo)
        chooseFileButton = view.findViewById(R.id.button_choose_file)

        AppPreferences.getAccountName(requireContext())?.let { savedName ->
            accountName.text = savedName
        }

        loadSavedAvatar()

        changeNameButton.setOnClickListener {
            showChangeNameDialog()
        }

        settingsButton.setOnClickListener { v ->
            v.findNavController().navigate(R.id.action_nav_account_to_nav_settings)
        }

        makePhotoButton.setOnClickListener {
            if (hasCameraPermissions()) {
                launchCameraWithMediaStore()
            } else {
                requestCameraPermissionsLauncher.launch(requiredCameraPermissions())
            }
        }

        chooseFileButton.setOnClickListener {
            if (hasMediaImagesPermission()) {
                openMediaStoreGalleryDialog()
            } else {
                requestMediaPermissionsLauncher.launch(requiredMediaPermissions())
            }
        }
    }

    private fun requiredCameraPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        } else {
            arrayOf(Manifest.permission.CAMERA)
        }
    }

    private fun hasCameraPermissions(): Boolean {
        val context = requireContext()
        return requiredCameraPermissions().all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun handlePermissionDenied(permissions: Array<String>, rationaleMessage: String) {
        val canAskAgain = permissions.any { permission ->
            shouldShowRequestPermissionRationale(permission)
        }

        if (canAskAgain) {
            Toast.makeText(requireContext(), rationaleMessage, Toast.LENGTH_SHORT).show()
        } else {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Требуется разрешение")
                .setMessage("$rationaleMessage Разрешите доступ в настройках приложения.")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Настройки") { _, _ ->
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", requireContext().packageName, null)
                    )
                    startActivity(intent)
                }
                .show()
        }
    }

    private fun launchCameraWithMediaStore() {
        val context = requireContext()
        val fileName = "avatar_${System.currentTimeMillis()}.jpg"
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/MobileScrobbler"
                )
            }
        }

        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }

        val photoUri = context.contentResolver.insert(collection, contentValues)
        if (photoUri == null) {
            Toast.makeText(context, "Не удалось создать файл для фото", Toast.LENGTH_SHORT).show()
            return
        }

        pendingPhotoUri = photoUri
        runCatching {
            takePictureLauncher.launch(photoUri)
        }.onFailure {
            pendingPhotoUri = null
            runCatching { context.contentResolver.delete(photoUri, null, null) }
            Toast.makeText(context, "Не удалось открыть камеру", Toast.LENGTH_SHORT).show()
        }
    }

    private fun requiredMediaPermissions(): Array<String> {
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
            )
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES
            )
            else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    private fun hasMediaImagesPermission(): Boolean {
        val context = requireContext()
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_MEDIA_IMAGES
                ) == PackageManager.PERMISSION_GRANTED ||
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
                        ) == PackageManager.PERMISSION_GRANTED
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_MEDIA_IMAGES
                ) == PackageManager.PERMISSION_GRANTED
            }
            else -> {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
    }

    private fun openMediaStoreGalleryDialog() {
        val appContext = requireContext().applicationContext

        viewLifecycleOwner.lifecycleScope.launch {
            val images = withContext(Dispatchers.IO) {
                queryMediaStoreImages(appContext)
            }

            if (images.isEmpty()) {
                Toast.makeText(
                    requireContext(),
                    "В галерее не найдено изображений",
                    Toast.LENGTH_SHORT
                ).show()
                return@launch
            }

            val context = requireContext()
            val padding = (12 * resources.displayMetrics.density).toInt()
            val gridHeight = (400 * resources.displayMetrics.density).toInt()

            var dialog: AlertDialog? = null
            val adapter = MediaStoreImageAdapter(viewLifecycleOwner.lifecycleScope) { selected ->
                dialog?.dismiss()
                saveAndDisplayAvatar(selected.contentUri)
            }
            adapter.submitList(images)

            val recyclerView = RecyclerView(context).apply {
                layoutManager = GridLayoutManager(context, 3)
                this.adapter = adapter
                setPadding(padding, padding, padding, padding)
                clipToPadding = false
            }

            val container = FrameLayout(context).apply {
                addView(
                    recyclerView,
                    FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        gridHeight
                    )
                )
            }

            val builder = MaterialAlertDialogBuilder(context)
                .setTitle("Выберите изображение")
                .setView(container)
                .setNegativeButton("Отмена", null)

            if (hasPartialMediaPermissionOnly()) {
                builder.setNeutralButton("Выбрать ещё") { _, _ ->
                    requestMediaPermissionsLauncher.launch(requiredMediaPermissions())
                }
            }

            dialog = builder.create()
            dialog.show()
        }
    }

    private fun hasPartialMediaPermissionOnly(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return false
        val context = requireContext()
        val fullGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_MEDIA_IMAGES
        ) == PackageManager.PERMISSION_GRANTED
        val partialGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
        ) == PackageManager.PERMISSION_GRANTED
        return !fullGranted && partialGranted
    }

    private fun queryMediaStoreImages(appContext: Context): List<MediaStoreImage> {
        val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME
        )
        val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"

        val result = mutableListOf<MediaStoreImage>()
        appContext.contentResolver.query(
            collection,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val name = cursor.getString(nameColumn).orEmpty()
                val contentUri = ContentUris.withAppendedId(collection, id)
                result += MediaStoreImage(id = id, displayName = name, contentUri = contentUri)
            }
        }
        return result
    }

    private fun loadSavedAvatar() {
        val appContext = requireContext().applicationContext
        val savedPath = AppPreferences.getAccountAvatarPath(appContext) ?: return

        viewLifecycleOwner.lifecycleScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                val file = File(savedPath)
                if (file.exists()) decodeAvatarBitmap(file) else null
            }
            if (bitmap != null) {
                accountImage.setImageBitmap(bitmap)
            }
        }
    }

    private fun saveAndDisplayAvatar(uri: Uri) {
        val appContext = requireContext().applicationContext

        viewLifecycleOwner.lifecycleScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                runCatching {
                    val tempFile = File(appContext.filesDir, TEMP_AVATAR_FILE_NAME)
                    val copied = appContext.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(tempFile).use { output ->
                            input.copyTo(output)
                        }
                        true
                    } ?: false

                    if (!copied) {
                        tempFile.delete()
                        return@runCatching null
                    }

                    val decoded = decodeAvatarBitmap(tempFile)
                    if (decoded == null) {
                        tempFile.delete()
                        return@runCatching null
                    }

                    val avatarFile = File(appContext.filesDir, AVATAR_FILE_NAME)
                    if (avatarFile.exists()) {
                        avatarFile.delete()
                    }
                    if (!tempFile.renameTo(avatarFile)) {
                        tempFile.copyTo(avatarFile, overwrite = true)
                        tempFile.delete()
                    }

                    AppPreferences.setAccountAvatarPath(appContext, avatarFile.absolutePath)
                    decoded
                }.getOrNull()
            }

            if (bitmap != null) {
                accountImage.setImageBitmap(bitmap)
            } else {
                Toast.makeText(
                    requireContext(),
                    "Не удалось загрузить изображение",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun decodeAvatarBitmap(file: File): Bitmap? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(file)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val width = info.size.width
                val height = info.size.height
                val maxSide = maxOf(width, height)
                if (maxSide > AVATAR_MAX_SIZE_PX) {
                    val scale = AVATAR_MAX_SIZE_PX.toFloat() / maxSide
                    decoder.setTargetSize(
                        (width * scale).toInt().coerceAtLeast(1),
                        (height * scale).toInt().coerceAtLeast(1)
                    )
                }
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > AVATAR_MAX_SIZE_PX ||
                bounds.outHeight / sampleSize > AVATAR_MAX_SIZE_PX
            ) {
                sampleSize *= 2
            }
            val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            BitmapFactory.decodeFile(file.absolutePath, options)
        }
    }

    private fun showChangeNameDialog() {
        val context = requireContext()
        val horizontalPadding = (24 * resources.displayMetrics.density).toInt()
        val topPadding = (12 * resources.displayMetrics.density).toInt()

        val textInputLayout = TextInputLayout(context).apply {
            hint = "Имя аккаунта"
        }

        val editText = TextInputEditText(textInputLayout.context).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            maxLines = 1
            val currentName = AppPreferences.getAccountName(context) ?: ""
            setText(currentName)
            setSelection(currentName.length)
        }
        textInputLayout.addView(editText)

        val container = FrameLayout(context).apply {
            setPadding(horizontalPadding, topPadding, horizontalPadding, 0)
            addView(textInputLayout)
        }

        val dialog = MaterialAlertDialogBuilder(context)
            .setTitle("Поменять имя")
            .setView(container)
            .setNegativeButton("Отмена", null)
            .setPositiveButton("Сохранить", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val newName = editText.text?.toString()?.trim().orEmpty()
                if (newName.isBlank()) {
                    textInputLayout.error = "Введите имя"
                } else {
                    textInputLayout.error = null
                    AppPreferences.setAccountName(context, newName)
                    accountName.text = newName
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }
    companion object {
        private const val AVATAR_FILE_NAME = "account_avatar"
        private const val TEMP_AVATAR_FILE_NAME = "account_avatar_tmp"
        private const val AVATAR_MAX_SIZE_PX = 512
        private const val STATE_PENDING_PHOTO_URI = "state_pending_photo_uri"
    }
}