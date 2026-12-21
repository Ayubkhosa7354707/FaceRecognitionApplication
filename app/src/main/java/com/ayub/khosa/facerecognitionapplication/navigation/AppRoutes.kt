package com.ayub.khosa.facerecognitionapplication.navigation





sealed class AppRoutes(
    var screen_route: String,
    var arguments: String
) {
    object Recognation : AppRoutes("/recognation", "") {
        val fullRoute = screen_route
    }

    object Traning : AppRoutes("/traning", "") {
        val fullRoute = screen_route + arguments
    }

    object Splash : AppRoutes("/splash", "") {
        val fullRoute = screen_route + arguments
    }

    object Selection : AppRoutes("/selection", "") {
        val fullRoute = screen_route + arguments
    }

    object Setting : AppRoutes("/setting", "") {
        val fullRoute = screen_route + arguments
    }


}