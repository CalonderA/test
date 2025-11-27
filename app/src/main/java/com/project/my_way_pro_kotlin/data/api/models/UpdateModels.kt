package com.project.my_way_pro_kotlin.data.api.models

import com.google.gson.annotations.SerializedName

data class AppUpdate(
    @SerializedName("version_code")
    val versionCode: Int? = null,
    @SerializedName("version_name")
    val versionName: String? = null,
    @SerializedName("is_mandatory")
    val isMandatory: Boolean? = null,
    @SerializedName("release_notes")
    val releaseNotes: String? = null,
    @SerializedName("download_url")
    val downloadUrl: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null
)
