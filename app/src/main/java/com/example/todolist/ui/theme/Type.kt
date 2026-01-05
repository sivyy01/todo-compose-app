package com.example.todolist.ui.theme

import android.content.Context
import android.graphics.Typeface

fun getRobotoRegular(context: Context): Typeface =
    Typeface.createFromAsset(context.assets, "fonts/roboto_regular.ttf")

fun getRobotoBold(context: Context): Typeface =
    Typeface.createFromAsset(context.assets, "fonts/roboto_bold.ttf")
