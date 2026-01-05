package com.example.todolist.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskDatabaseTest {

    private lateinit var database: TaskDatabase
    private lateinit var taskDao: TaskDao
    private lateinit var categoryDao: CategoryDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            TaskDatabase::class.java
        ).allowMainThreadQueries().build()

        taskDao = database.taskDao()
        categoryDao = database.categoryDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun testInsertAndReadTask() = runBlocking {
        val category = CategoryEntity(id = 1, name = "Work")
        categoryDao.insert(category)

        val task = TaskEntity(id = 1, title = "Test Task", description = "Testing Room", categoryId = 1)
        taskDao.insert(task)

        val tasks = taskDao.getAllTasks()
        assertEquals(1, tasks.size)
        assertEquals("Test Task", tasks[0].title)
        assertEquals("Work", tasks[0].category.name)
    }
}
