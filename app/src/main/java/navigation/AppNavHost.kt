package com.example.todolist.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.todolist.data.TaskEntity
import com.example.todolist.ui.task.ArchivedTasksScreen
import com.example.todolist.ui.task.CategoryScreen
import com.example.todolist.ui.task.TaskEditScreen
import com.example.todolist.ui.task.TaskListScreen
import com.example.todolist.viewmodel.TaskViewModel

@Composable
fun AppNavHost(navController: NavHostController) {
    val taskViewModel: TaskViewModel = hiltViewModel()

    NavHost(navController = navController, startDestination = "taskList") {

        composable("taskList") {
            TaskListScreen(
                viewModel = taskViewModel,
                onTaskClick = { task: TaskEntity ->
                    navController.navigate("taskEdit/${task.id}")
                },
                onAddTaskClick = {
                    navController.navigate("taskEdit/-1")
                },
                onOpenArchive = {
                    navController.navigate("archive")
                }
            )
        }

        composable("taskEdit/{taskId}") { backStackEntry ->
            val taskId = backStackEntry.arguments
                ?.getString("taskId")
                ?.toLongOrNull()

            TaskEditScreen(
                taskId = taskId,
                viewModel = taskViewModel,
                onBack = { navController.popBackStack() },
                onManageCategories = { navController.navigate("categoryScreen") }
            )
        }

        composable("categoryScreen") {
            CategoryScreen(
                viewModel = taskViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable("archive") {
            ArchivedTasksScreen(
                viewModel = taskViewModel,
                onBack = { navController.popBackStack() },
                onTaskClick = { task ->
                    navController.navigate("taskEdit/${task.id}")
                }
            )
        }
    }
}
