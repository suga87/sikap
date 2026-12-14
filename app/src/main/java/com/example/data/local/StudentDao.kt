package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Student
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Query("SELECT * FROM students ORDER BY currentPoints DESC, name ASC")
    fun getAllStudentsFlow(): Flow<List<Student>>

    @Query("SELECT * FROM students ORDER BY currentPoints DESC, name ASC")
    suspend fun getAllStudentsList(): List<Student>

    @Query("SELECT * FROM students WHERE nisn = :nisn LIMIT 1")
    fun getStudentByNisnFlow(nisn: String): Flow<Student?>

    @Query("SELECT * FROM students WHERE nisn = :nisn LIMIT 1")
    suspend fun getStudentByNisn(nisn: String): Student?

    @Query("SELECT * FROM students WHERE className = :className ORDER BY currentPoints DESC, name ASC")
    fun getStudentsByClassFlow(className: String): Flow<List<Student>>

    @Query("SELECT DISTINCT className FROM students ORDER BY className ASC")
    fun getAllClassesFlow(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(students: List<Student>)

    @Update
    suspend fun updateStudent(student: Student)

    @Delete
    suspend fun deleteStudent(student: Student)

    @Query("DELETE FROM students WHERE nisn = :nisn")
    suspend fun deleteStudentByNisn(nisn: String)

    @Query("DELETE FROM students")
    suspend fun deleteAllStudents()

    @Query("SELECT COUNT(*) FROM students")
    fun getStudentCountFlow(): Flow<Int>
}
