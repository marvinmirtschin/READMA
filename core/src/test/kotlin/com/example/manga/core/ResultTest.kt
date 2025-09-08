package com.example.manga.core

import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class ResultTest {
    
    @Test
    fun `success result contains data`() {
        val result = Result.Success("test data")
        assertEquals("test data", result.data)
        assertEquals("test data", result.getOrNull())
        assertEquals("test data", result.getOrThrow())
    }
    
    @Test
    fun `failure result contains exception`() {
        val exception = RuntimeException("test error")
        val result = Result.Failure(exception)
        assertEquals(exception, result.exception)
        assertNull(result.getOrNull())
        assertThrows(RuntimeException::class.java) { result.getOrThrow() }
    }
    
    @Test
    fun `map transforms success data`() {
        val result = Result.Success(5)
        val mapped = result.map { it * 2 }
        assertTrue(mapped is Result.Success)
        assertEquals(10, (mapped as Result.Success).data)
    }
    
    @Test
    fun `map preserves failure`() {
        val exception = RuntimeException("test error")
        val result = Result.Failure(exception)
        val mapped = result.map { "transformed" }
        assertTrue(mapped is Result.Failure)
        assertEquals(exception, (mapped as Result.Failure).exception)
    }
    
    @Test
    fun `safeCall wraps successful execution`() = runTest {
        val result = safeCall { "success" }
        assertTrue(result is Result.Success)
        assertEquals("success", (result as Result.Success).data)
    }
    
    @Test
    fun `safeCall wraps exception`() = runTest {
        val result = safeCall { throw RuntimeException("error") }
        assertTrue(result is Result.Failure)
        assertTrue((result as Result.Failure).exception is RuntimeException)
    }
}
