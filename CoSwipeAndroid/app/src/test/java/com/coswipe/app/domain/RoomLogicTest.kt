package com.coswipe.app.domain

import org.junit.Assert.*
import org.junit.Test
class RoomLogicTest {
    private val initial = Room("AB23CD", "host", setOf("host"))
    private val a = Content("a", "A")
    private val b = Content("b", "B")
    private val joined = RoomLogic.join(initial, "guest", "Lucía")
    private val started = RoomLogic.start(joined, "host", Filters(), listOf(a,b))
    @Test fun pinRequiresSixAllowedCharacters() { assertTrue(RoomLogic.validPin("AB23CD")); assertFalse(RoomLogic.validPin("AB23C")); assertFalse(RoomLogic.validPin("AB01CD")) }
    @Test fun aliasAndLeaveLobby() { assertEquals("Lucía", joined.aliases["guest"]); assertEquals(setOf("host"), RoomLogic.leave(joined,"guest").members) }
    @Test fun joinIsIdempotent() { assertEquals(started, RoomLogic.join(started, "guest")) }
    @Test(expected = IllegalArgumentException::class) fun rejectsNewJoinAfterStart() { RoomLogic.join(started, "late") }
    @Test(expected = IllegalArgumentException::class) fun guestCannotStart() { RoomLogic.start(joined, "guest", Filters(), listOf(a)) }
    @Test(expected = IllegalArgumentException::class) fun guestCannotConfigure() { RoomLogic.configure(joined, "guest", Filters()) }
    @Test(expected = IllegalArgumentException::class) fun cannotFinishEarly() { RoomLogic.finalize(started,"host") }
    @Test(expected = IllegalArgumentException::class) fun cannotSkipVoting() { RoomLogic.finalize(initial,"host") }
    @Test fun matchStopsVotingImmediately() {
        var room = RoomLogic.vote(started, "host", "a", Vote.LIKE)
        assertEquals(Phase.VOTING, room.phase); assertNull(room.match)
        room = RoomLogic.vote(room, "guest", "a", Vote.LIKE)
        assertEquals(Phase.FINALIZED, room.phase); assertEquals(a, room.match)
        assertFalse(room.allFinished); assertEquals(listOf(a), room.matches)
    }
    @Test fun rejectedCardDoesNotEndVoting() {
        var room = RoomLogic.vote(started, "host", "a", Vote.LIKE)
        room = RoomLogic.vote(room, "guest", "a", Vote.PASS)
        assertEquals(Phase.VOTING, room.phase); assertNull(room.match)
        room = RoomLogic.vote(room, "host", "b", Vote.LIKE)
        room = RoomLogic.vote(room, "guest", "b", Vote.LIKE)
        assertEquals(b, room.match); assertEquals(Phase.FINALIZED, room.phase)
    }
    @Test fun exhaustedDeckWithoutMatchClosesRoom() {
        var room = RoomLogic.vote(started, "host", "a", Vote.PASS)
        room = RoomLogic.vote(room, "guest", "a", Vote.LIKE)
        room = RoomLogic.vote(room, "host", "b", Vote.LIKE)
        room = RoomLogic.vote(room, "guest", "b", Vote.PASS)
        assertEquals(Phase.FINALIZED, room.phase); assertNull(room.match)
    }
    @Test fun soloDemoFinishesAtFirstLike() {
        val solo = RoomLogic.start(initial, "host", Filters(), listOf(a,b))
        val room = RoomLogic.vote(solo,"host","a",Vote.LIKE)
        assertEquals(Phase.FINALIZED,room.phase); assertEquals(a,room.match)
        assertFalse(room.allFinished)
    }
    @Test(expected = IllegalArgumentException::class) fun cannotVoteTwice() { RoomLogic.vote(RoomLogic.vote(started,"host","a",Vote.LIKE), "host", "a", Vote.PASS) }
    @Test fun exitDuringVotingPreservesRoom() { assertEquals(started, RoomLogic.leave(started, "guest")) }
    @Test fun hostCanDeleteLobby() { assertEquals(Phase.CLOSED, RoomLogic.delete(joined,"host").phase) }
    @Test(expected = IllegalArgumentException::class) fun cannotDeleteVotingRoom() { RoomLogic.delete(started,"host") }
    @Test fun progressCountsVotes() { assertEquals(.5f, RoomLogic.vote(started,"guest","a",Vote.PASS).progress("guest"), .001f) }
}
