package com.example.tantimatrimony.data

import android.util.Log
import com.example.tantimatrimony.model.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*

class MatrimonyRepository {

  companion object {
    private const val TAG = "MatrimonyRepository"
    const val FIRESTORE_PROJECT_NAME = "Default Gemini Project"
    const val FIRESTORE_DATABASE_NAME = "tantimatrimony"
    const val MALE_USER_COLLECTION = "tantimatrimony_MaleUser"
    const val FEMALE_USER_COLLECTION = "tantimatrimony_FemaleUser"
    const val AGENT_USER_COLLECTION = "tantimatrimony_AgentUser"
    const val VERIFICATION_COLLECTION = "tantimatrimony_VerificationRequest"
    const val CHAT_COLLECTION = "tantimatrimony_ChatMessage"
    const val USER_APPROVAL_COLLECTION = "tantimatrimony_TantiUserApproval"
  }

  private val _profiles = MutableStateFlow<List<MatrimonyProfile>>(initialProfiles())
  val profiles: StateFlow<List<MatrimonyProfile>> = _profiles.asStateFlow()

  private val _agents = MutableStateFlow<List<AgentDetail>>(initialAgents())
  val agents: StateFlow<List<AgentDetail>> = _agents.asStateFlow()

  private val _allMessages = MutableStateFlow<List<ChatMessage>>(initialMessagesList())
  val allMessages: StateFlow<List<ChatMessage>> = _allMessages.asStateFlow()

  val messages: StateFlow<Map<String, List<ChatMessage>>> = _allMessages.map { list ->
    list.groupBy { it.profileId.ifBlank { it.receiverId } }
  }.stateIn(CoroutineScope(Dispatchers.Default), SharingStarted.Eagerly, emptyMap())

  private val _verifications = MutableStateFlow<List<VerificationRequest>>(initialVerifications())
  val verifications: StateFlow<List<VerificationRequest>> = _verifications.asStateFlow()

  private val _interestRequests = MutableStateFlow<List<InterestRequest>>(initialInterestRequests())
  val interestRequests: StateFlow<List<InterestRequest>> = _interestRequests.asStateFlow()

  private val _communityEvents = MutableStateFlow<List<CommunityEvent>>(initialCommunityEvents())
  val communityEvents: StateFlow<List<CommunityEvent>> = _communityEvents.asStateFlow()

  private val deletedProfileIds = mutableSetOf<String>()
  private val deletedEventIds = mutableSetOf<String>()

  init {
    listenToFirestoreCollections()
  }

  private fun getFirestoreInstance(): FirebaseFirestore {
    return try {
      FirebaseFirestore.getInstance(FIRESTORE_DATABASE_NAME)
    } catch (_: Exception) {
      FirebaseFirestore.getInstance()
    }
  }

  private fun listenToFirestoreCollections() {
    try {
      val defaultDb = FirebaseFirestore.getInstance()
      val namedDb = getFirestoreInstance()

      // Real-time listener for MaleUser collections
      val handleMaleSnapshot = { snapshot: QuerySnapshot?, error: Exception? ->
        if (error != null) {
          Log.w(TAG, "MaleUser listen failed", error)
        } else if (snapshot != null && !snapshot.isEmpty) {
          val maleProfiles = snapshot.documents.mapNotNull { doc ->
            doc.toObject(MaleUser::class.java)?.toMatrimonyProfile()
          }.filter { !deletedProfileIds.contains(it.id) }
          mergeProfiles(maleProfiles)
        }
      }

      defaultDb.collection("MaleUser").addSnapshotListener { s, e -> handleMaleSnapshot(s, e) }
      namedDb.collection(MALE_USER_COLLECTION).addSnapshotListener { s, e -> handleMaleSnapshot(s, e) }
      namedDb.collection(FIRESTORE_DATABASE_NAME).document("data").collection("MaleUser")
        .addSnapshotListener { s, e -> handleMaleSnapshot(s, e) }

      // Real-time listener for FemaleUser collections
      val handleFemaleSnapshot = { snapshot: QuerySnapshot?, error: Exception? ->
        if (error != null) {
          Log.w(TAG, "FemaleUser listen failed", error)
        } else if (snapshot != null && !snapshot.isEmpty) {
          val femaleProfiles = snapshot.documents.mapNotNull { doc ->
            doc.toObject(FemaleUser::class.java)?.toMatrimonyProfile()
          }.filter { !deletedProfileIds.contains(it.id) }
          mergeProfiles(femaleProfiles)
        }
      }

      defaultDb.collection("FemaleUser").addSnapshotListener { s, e -> handleFemaleSnapshot(s, e) }
      namedDb.collection(FEMALE_USER_COLLECTION).addSnapshotListener { s, e -> handleFemaleSnapshot(s, e) }
      namedDb.collection(FIRESTORE_DATABASE_NAME).document("data").collection("FemaleUser")
        .addSnapshotListener { s, e -> handleFemaleSnapshot(s, e) }

      // Real-time listener for AgentUser collections
      val handleAgentSnapshot = { snapshot: QuerySnapshot?, error: Exception? ->
        if (error != null) {
          Log.w(TAG, "AgentUser listen failed", error)
        } else if (snapshot != null && !snapshot.isEmpty) {
          val agentList = snapshot.documents.mapNotNull { doc ->
            doc.toObject(AgentUser::class.java)?.toAgentDetail()
          }.filter { !deletedProfileIds.contains(it.id) }
          if (agentList.isNotEmpty()) {
            val existingIds = agentList.map { it.id }.toSet()
            val defaultAgents = initialAgents().filter { it.id !in existingIds && !deletedProfileIds.contains(it.id) }
            _agents.value = agentList + defaultAgents
          }
        }
      }

      defaultDb.collection("AgentUser").addSnapshotListener { s, e -> handleAgentSnapshot(s, e) }
      namedDb.collection(AGENT_USER_COLLECTION).addSnapshotListener { s, e -> handleAgentSnapshot(s, e) }
      namedDb.collection(FIRESTORE_DATABASE_NAME).document("data").collection("AgentUser")
        .addSnapshotListener { s, e -> handleAgentSnapshot(s, e) }

      // Real-time listener for ChatMessage collection
      val handleChatSnapshot = { snapshot: QuerySnapshot?, error: Exception? ->
        if (error != null) {
          Log.w(TAG, "ChatMessage listen failed", error)
        } else if (snapshot != null && !snapshot.isEmpty) {
          val fetchedMsgs = snapshot.documents.mapNotNull { doc ->
            doc.toObject(ChatMessage::class.java)
          }
          if (fetchedMsgs.isNotEmpty()) {
            val currentList = _allMessages.value.toMutableList()
            var changed = false
            for (msg in fetchedMsgs) {
              val pId = msg.profileId.ifBlank { msg.receiverId }
              if (!deletedProfileIds.contains(pId) && !deletedProfileIds.contains(msg.senderId)) {
                if (currentList.none { it.id == msg.id }) {
                  currentList.add(msg)
                  changed = true
                }
              }
            }
            if (changed) {
              currentList.sortBy { it.timestamp }
              _allMessages.value = currentList
            }
          }
        }
      }

      defaultDb.collection("ChatMessage").addSnapshotListener { s, e -> handleChatSnapshot(s, e) }
      namedDb.collection(CHAT_COLLECTION).addSnapshotListener { s, e -> handleChatSnapshot(s, e) }
      namedDb.collection(FIRESTORE_DATABASE_NAME).document("data").collection("ChatMessage")
        .addSnapshotListener { s, e -> handleChatSnapshot(s, e) }

      // Real-time listener for CommunityEvent collection
      val handleEventSnapshot = { snapshot: QuerySnapshot?, error: Exception? ->
        if (error != null) {
          Log.w(TAG, "CommunityEvent listen failed", error)
        } else if (snapshot != null) {
          val eventList = snapshot.documents.mapNotNull { doc ->
            doc.toObject(CommunityEvent::class.java)
          }.filter { !deletedEventIds.contains(it.id) }
          val existingIds = eventList.map { it.id }.toSet()
          val defaultEvents = initialCommunityEvents().filter { it.id !in existingIds && !deletedEventIds.contains(it.id) }
          _communityEvents.value = (eventList + defaultEvents).sortedByDescending { it.timestamp }
        }
      }

      defaultDb.collection("CommunityEvent").addSnapshotListener { s, e -> handleEventSnapshot(s, e) }
      namedDb.collection("tantimatrimony_CommunityEvent").addSnapshotListener { s, e -> handleEventSnapshot(s, e) }
      namedDb.collection(FIRESTORE_DATABASE_NAME).document("data").collection("CommunityEvent")
        .addSnapshotListener { s, e -> handleEventSnapshot(s, e) }

    } catch (e: Exception) {
      Log.e(TAG, "Firestore initialization error (using fallback local data)", e)
    }
  }

  fun syncWithFirestore() {
    try {
      val firestore = getFirestoreInstance()

      firestore.collection(MALE_USER_COLLECTION).get()
        .addOnSuccessListener { snapshot ->
          if (snapshot != null && !snapshot.isEmpty) {
            val maleProfiles = snapshot.documents.mapNotNull { doc ->
              doc.toObject(MaleUser::class.java)?.toMatrimonyProfile()
            }.filter { !deletedProfileIds.contains(it.id) }
            mergeProfiles(maleProfiles)
            Log.d(TAG, "[$FIRESTORE_PROJECT_NAME / $FIRESTORE_DATABASE_NAME] MaleUser collection synced: ${maleProfiles.size} items")
          }
        }

      firestore.collection(FEMALE_USER_COLLECTION).get()
        .addOnSuccessListener { snapshot ->
          if (snapshot != null && !snapshot.isEmpty) {
            val femaleProfiles = snapshot.documents.mapNotNull { doc ->
              doc.toObject(FemaleUser::class.java)?.toMatrimonyProfile()
            }.filter { !deletedProfileIds.contains(it.id) }
            mergeProfiles(femaleProfiles)
            Log.d(TAG, "[$FIRESTORE_PROJECT_NAME / $FIRESTORE_DATABASE_NAME] FemaleUser collection synced: ${femaleProfiles.size} items")
          }
        }

      firestore.collection(AGENT_USER_COLLECTION).get()
        .addOnSuccessListener { snapshot ->
          if (snapshot != null && !snapshot.isEmpty) {
            val agentList = snapshot.documents.mapNotNull { doc ->
              doc.toObject(AgentUser::class.java)?.toAgentDetail()
            }.filter { !deletedProfileIds.contains(it.id) }
            if (agentList.isNotEmpty()) {
              val existingIds = agentList.map { it.id }.toSet()
              val defaultAgents = initialAgents().filter { it.id !in existingIds && !deletedProfileIds.contains(it.id) }
              _agents.value = agentList + defaultAgents
            }
            Log.d(TAG, "[$FIRESTORE_PROJECT_NAME / $FIRESTORE_DATABASE_NAME] AgentUser collection synced: ${agentList.size} items")
          }
        }

      firestore.collection(CHAT_COLLECTION).get()
        .addOnSuccessListener { snapshot ->
          if (snapshot != null && !snapshot.isEmpty) {
            val fetchedMsgs = snapshot.documents.mapNotNull { doc ->
              doc.toObject(ChatMessage::class.java)
            }
            if (fetchedMsgs.isNotEmpty()) {
              val currentList = _allMessages.value.toMutableList()
              var changed = false
              for (msg in fetchedMsgs) {
                if (currentList.none { it.id == msg.id }) {
                  currentList.add(msg)
                  changed = true
                }
              }
              if (changed) {
                currentList.sortBy { it.timestamp }
                _allMessages.value = currentList
              }
            }
          }
        }
    } catch (e: Exception) {
      Log.e(TAG, "Firestore manual sync failed", e)
    }
  }

  private fun mergeProfiles(newProfiles: List<MatrimonyProfile>) {
    val existingMap = _profiles.value.associateBy { it.id }.toMutableMap()
    for (p in newProfiles) {
      if (!deletedProfileIds.contains(p.id)) {
        existingMap[p.id] = p
      }
    }
    _profiles.value = existingMap.values.filter { !deletedProfileIds.contains(it.id) }
  }

  fun saveMaleUser(user: MaleUser): MaleUser {
    val docId = if (user.id.isBlank()) "male_${System.currentTimeMillis()}" else user.id
    val updatedUser = user.copy(id = docId)
    val profile = updatedUser.toMatrimonyProfile()
    _profiles.value = listOf(profile) + _profiles.value.filter { it.id != profile.id }

    val mapData = updatedUser.toMap()

    try {
      FirebaseFirestore.getInstance().collection("MaleUser").document(docId).set(mapData)
        .addOnSuccessListener { Log.d(TAG, "MaleUser successfully written to default Firestore!") }
        .addOnFailureListener { e -> Log.w(TAG, "Error writing MaleUser to default Firestore", e) }
    } catch (e: Exception) {
      Log.e(TAG, "Default Firestore save MaleUser failed", e)
    }

    try {
      val firestore = getFirestoreInstance()
      firestore.collection(MALE_USER_COLLECTION).document(docId).set(mapData)
        .addOnSuccessListener { Log.d(TAG, "[$FIRESTORE_PROJECT_NAME / $FIRESTORE_DATABASE_NAME] MaleUser written to $MALE_USER_COLLECTION!") }
        .addOnFailureListener { e -> Log.w(TAG, "Error writing MaleUser to tantimatrimony Firestore", e) }

      firestore.collection(FIRESTORE_DATABASE_NAME).document("data").collection("MaleUser").document(docId).set(mapData)
    } catch (e: Exception) {
      Log.e(TAG, "tantimatrimony Firestore save MaleUser failed", e)
    }
    return updatedUser
  }

  fun saveFemaleUser(user: FemaleUser): FemaleUser {
    val docId = if (user.id.isBlank()) "female_${System.currentTimeMillis()}" else user.id
    val updatedUser = user.copy(id = docId)
    val profile = updatedUser.toMatrimonyProfile()
    _profiles.value = listOf(profile) + _profiles.value.filter { it.id != profile.id }

    val mapData = updatedUser.toMap()

    try {
      FirebaseFirestore.getInstance().collection("FemaleUser").document(docId).set(mapData)
        .addOnSuccessListener { Log.d(TAG, "FemaleUser successfully written to default Firestore!") }
        .addOnFailureListener { e -> Log.w(TAG, "Error writing FemaleUser to default Firestore", e) }
    } catch (e: Exception) {
      Log.e(TAG, "Default Firestore save FemaleUser failed", e)
    }

    try {
      val firestore = getFirestoreInstance()
      firestore.collection(FEMALE_USER_COLLECTION).document(docId).set(mapData)
        .addOnSuccessListener { Log.d(TAG, "[$FIRESTORE_PROJECT_NAME / $FIRESTORE_DATABASE_NAME] FemaleUser written to $FEMALE_USER_COLLECTION!") }
        .addOnFailureListener { e -> Log.w(TAG, "Error writing FemaleUser to tantimatrimony Firestore", e) }

      firestore.collection(FIRESTORE_DATABASE_NAME).document("data").collection("FemaleUser").document(docId).set(mapData)
    } catch (e: Exception) {
      Log.e(TAG, "tantimatrimony Firestore save FemaleUser failed", e)
    }
    return updatedUser
  }

  fun saveAgentUser(agent: AgentUser): AgentUser {
    val docId = if (agent.id.isBlank()) "agent_${System.currentTimeMillis()}" else agent.id
    val updatedAgent = agent.copy(id = docId)
    val agentDetail = updatedAgent.toAgentDetail()
    _agents.value = listOf(agentDetail) + _agents.value.filter { it.id != agentDetail.id }

    val mapData = updatedAgent.toMap()

    try {
      FirebaseFirestore.getInstance().collection("AgentUser").document(docId).set(mapData)
        .addOnSuccessListener { Log.d(TAG, "AgentUser successfully written to default Firestore!") }
        .addOnFailureListener { e -> Log.w(TAG, "Error writing AgentUser to default Firestore", e) }
    } catch (e: Exception) {
      Log.e(TAG, "Default Firestore save AgentUser failed", e)
    }

    try {
      val firestore = getFirestoreInstance()
      firestore.collection(AGENT_USER_COLLECTION).document(docId).set(mapData)
        .addOnSuccessListener { Log.d(TAG, "[$FIRESTORE_PROJECT_NAME / $FIRESTORE_DATABASE_NAME] AgentUser written to $AGENT_USER_COLLECTION!") }
        .addOnFailureListener { e -> Log.w(TAG, "Error writing AgentUser to tantimatrimony Firestore", e) }

      firestore.collection(FIRESTORE_DATABASE_NAME).document("data").collection("AgentUser").document(docId).set(mapData)
    } catch (e: Exception) {
      Log.e(TAG, "tantimatrimony Firestore save AgentUser failed", e)
    }
    return updatedAgent
  }

  fun deleteMaleUser(userId: String, contactNumber: String = "", userName: String = "") {
    if (userId.isNotBlank()) deletedProfileIds.add(userId)

    val matchingIds = _profiles.value.filter { p ->
      val matchesId = userId.isNotBlank() && p.id == userId
      val matchesContact = contactNumber.isNotBlank() && (p.contactNumber == contactNumber || p.activeContactNumber == contactNumber)
      val matchesName = userName.isNotBlank() && p.name.equals(userName, ignoreCase = true) && p.gender.equals("Male", ignoreCase = true)
      matchesId || matchesContact || matchesName
    }.map { it.id }

    deletedProfileIds.addAll(matchingIds)

    _profiles.value = _profiles.value.filter { p -> p.id !in deletedProfileIds && !matchingIds.contains(p.id) }

    if (userName.isNotBlank()) {
      _verifications.value = _verifications.value.filter { !it.fullName.equals(userName, ignoreCase = true) }
    }

    _allMessages.value = _allMessages.value.filter { msg ->
      msg.senderId !in matchingIds && msg.receiverId !in matchingIds && msg.profileId !in matchingIds &&
        !deletedProfileIds.contains(msg.senderId) && !deletedProfileIds.contains(msg.receiverId)
    }

    try {
      val defaultDb = FirebaseFirestore.getInstance()
      val namedDb = getFirestoreInstance()

      val idsToDelete = (matchingIds + userId).filter { it.isNotBlank() }.toSet()
      for (id in idsToDelete) {
        defaultDb.collection("MaleUser").document(id).delete()
        namedDb.collection(MALE_USER_COLLECTION).document(id).delete()
        namedDb.collection(FIRESTORE_DATABASE_NAME).document("data").collection("MaleUser").document(id).delete()
        Log.d(TAG, "MaleUser $id deleted from Firestore")
      }

      if (contactNumber.isNotBlank()) {
        defaultDb.collection("MaleUser").whereEqualTo("contactNumber", contactNumber).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }
        namedDb.collection(MALE_USER_COLLECTION).whereEqualTo("contactNumber", contactNumber).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }
        namedDb.collection(FIRESTORE_DATABASE_NAME).document("data").collection("MaleUser").whereEqualTo("contactNumber", contactNumber).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }
      }

      if (userName.isNotBlank()) {
        defaultDb.collection("MaleUser").whereEqualTo("name", userName).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }
        namedDb.collection(MALE_USER_COLLECTION).whereEqualTo("name", userName).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }
        namedDb.collection(FIRESTORE_DATABASE_NAME).document("data").collection("MaleUser").whereEqualTo("name", userName).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }

        defaultDb.collection("VerificationRequest").whereEqualTo("fullName", userName).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }
        namedDb.collection(VERIFICATION_COLLECTION).whereEqualTo("fullName", userName).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }
      }
    } catch (e: Exception) {
      Log.e(TAG, "Delete MaleUser failed", e)
    }
  }

  fun deleteFemaleUser(userId: String, contactNumber: String = "", userName: String = "") {
    if (userId.isNotBlank()) deletedProfileIds.add(userId)

    val matchingIds = _profiles.value.filter { p ->
      val matchesId = userId.isNotBlank() && p.id == userId
      val matchesContact = contactNumber.isNotBlank() && (p.contactNumber == contactNumber || p.activeContactNumber == contactNumber)
      val matchesName = userName.isNotBlank() && p.name.equals(userName, ignoreCase = true) && p.gender.equals("Female", ignoreCase = true)
      matchesId || matchesContact || matchesName
    }.map { it.id }

    deletedProfileIds.addAll(matchingIds)

    _profiles.value = _profiles.value.filter { p -> p.id !in deletedProfileIds && !matchingIds.contains(p.id) }

    if (userName.isNotBlank()) {
      _verifications.value = _verifications.value.filter { !it.fullName.equals(userName, ignoreCase = true) }
    }

    _allMessages.value = _allMessages.value.filter { msg ->
      msg.senderId !in matchingIds && msg.receiverId !in matchingIds && msg.profileId !in matchingIds &&
        !deletedProfileIds.contains(msg.senderId) && !deletedProfileIds.contains(msg.receiverId)
    }

    try {
      val defaultDb = FirebaseFirestore.getInstance()
      val namedDb = getFirestoreInstance()

      val idsToDelete = (matchingIds + userId).filter { it.isNotBlank() }.toSet()
      for (id in idsToDelete) {
        defaultDb.collection("FemaleUser").document(id).delete()
        namedDb.collection(FEMALE_USER_COLLECTION).document(id).delete()
        namedDb.collection(FIRESTORE_DATABASE_NAME).document("data").collection("FemaleUser").document(id).delete()
        Log.d(TAG, "FemaleUser $id deleted from Firestore")
      }

      if (contactNumber.isNotBlank()) {
        defaultDb.collection("FemaleUser").whereEqualTo("contactNumber", contactNumber).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }
        namedDb.collection(FEMALE_USER_COLLECTION).whereEqualTo("contactNumber", contactNumber).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }
        namedDb.collection(FIRESTORE_DATABASE_NAME).document("data").collection("FemaleUser").whereEqualTo("contactNumber", contactNumber).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }
      }

      if (userName.isNotBlank()) {
        defaultDb.collection("FemaleUser").whereEqualTo("name", userName).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }
        namedDb.collection(FEMALE_USER_COLLECTION).whereEqualTo("name", userName).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }
        namedDb.collection(FIRESTORE_DATABASE_NAME).document("data").collection("FemaleUser").whereEqualTo("name", userName).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }

        defaultDb.collection("VerificationRequest").whereEqualTo("fullName", userName).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }
        namedDb.collection(VERIFICATION_COLLECTION).whereEqualTo("fullName", userName).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }
      }
    } catch (e: Exception) {
      Log.e(TAG, "Delete FemaleUser failed", e)
    }
  }

  fun deleteAgentUser(agentId: String, phone: String = "", agentName: String = "") {
    if (agentId.isNotBlank()) deletedProfileIds.add(agentId)

    val matchingIds = _agents.value.filter { a ->
      val matchesId = agentId.isNotBlank() && a.id == agentId
      val matchesPhone = phone.isNotBlank() && (a.phone == phone || a.whatsapp == phone)
      val matchesName = agentName.isNotBlank() && a.agentName.equals(agentName, ignoreCase = true)
      matchesId || matchesPhone || matchesName
    }.map { it.id }

    deletedProfileIds.addAll(matchingIds)

    _agents.value = _agents.value.filter { a -> a.id !in deletedProfileIds && !matchingIds.contains(a.id) }

    try {
      val defaultDb = FirebaseFirestore.getInstance()
      val namedDb = getFirestoreInstance()

      val idsToDelete = (matchingIds + agentId).filter { it.isNotBlank() }.toSet()
      for (id in idsToDelete) {
        defaultDb.collection("AgentUser").document(id).delete()
        namedDb.collection(AGENT_USER_COLLECTION).document(id).delete()
        namedDb.collection(FIRESTORE_DATABASE_NAME).document("data").collection("AgentUser").document(id).delete()
        Log.d(TAG, "AgentUser $id deleted from Firestore")
      }

      if (phone.isNotBlank()) {
        defaultDb.collection("AgentUser").whereEqualTo("phone", phone).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }
        namedDb.collection(AGENT_USER_COLLECTION).whereEqualTo("phone", phone).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }
        namedDb.collection(FIRESTORE_DATABASE_NAME).document("data").collection("AgentUser").whereEqualTo("phone", phone).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }
      }

      if (agentName.isNotBlank()) {
        defaultDb.collection("AgentUser").whereEqualTo("agentName", agentName).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }
        namedDb.collection(AGENT_USER_COLLECTION).whereEqualTo("agentName", agentName).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }
        namedDb.collection(FIRESTORE_DATABASE_NAME).document("data").collection("AgentUser").whereEqualTo("agentName", agentName).get()
          .addOnSuccessListener { snapshot -> for (doc in snapshot.documents) { doc.reference.delete() } }
      }
    } catch (e: Exception) {
      Log.e(TAG, "Delete AgentUser failed", e)
    }
  }

  fun toggleShortlist(profileId: String) {
    _profiles.value = _profiles.value.map {
      if (it.id == profileId) it.copy(isShortlisted = !it.isShortlisted)
      else it
    }
  }

  fun sendInterest(profileId: String) {
    expressInterest("p2", "Rohit Tanti", profileId)
  }

  fun expressInterest(senderId: String, senderName: String, targetProfileId: String) {
    val effSenderId = senderId.ifBlank { "p2" }
    val effSenderName = senderName.ifBlank { "You" }
    val targetProfile = _profiles.value.firstOrNull { it.id == targetProfileId }
    val targetName = targetProfile?.name ?: "Member"

    _profiles.value = _profiles.value.map {
      if (it.id == targetProfileId) it.copy(interestSent = true, connectStatus = "PENDING_SENT") else it
    }

    val req = InterestRequest(
      id = "ir_${System.currentTimeMillis()}",
      senderId = effSenderId,
      senderName = effSenderName,
      receiverId = targetProfileId,
      receiverName = targetName,
      status = "PENDING",
      timestamp = System.currentTimeMillis()
    )

    _interestRequests.value = _interestRequests.value.filter {
      !(it.senderId == effSenderId && it.receiverId == targetProfileId)
    } + req

    saveInterestToFirestore(req)
  }

  fun acceptConnectRequest(currentUserId: String, currentUserName: String, partnerProfileId: String) {
    val effCurrentId = currentUserId.ifBlank { "p2" }
    val effCurrentName = currentUserName.ifBlank { "You" }

    val partnerProfile = _profiles.value.firstOrNull { it.id == partnerProfileId }
    val partnerName = partnerProfile?.name ?: "Member"

    _interestRequests.value = _interestRequests.value.map { req ->
      if ((req.senderId == partnerProfileId && req.receiverId == effCurrentId) ||
          (req.senderId == effCurrentId && req.receiverId == partnerProfileId) ||
          (req.senderName.equals(partnerName, ignoreCase = true) && req.receiverName.equals(effCurrentName, ignoreCase = true))) {
        req.copy(status = "ACCEPTED")
      } else {
        req
      }
    }

    _profiles.value = _profiles.value.map {
      if (it.id == partnerProfileId) it.copy(connectStatus = "ACCEPTED") else it
    }

    val userMsg = ChatMessage(
      id = "msg_${System.currentTimeMillis()}",
      senderId = effCurrentId,
      senderName = effCurrentName,
      receiverId = partnerProfileId,
      receiverName = partnerName,
      profileId = partnerProfileId,
      message = "Accepted your Connect Request! We are now connected.",
      timestamp = System.currentTimeMillis(),
      isFromMe = true
    )

    _allMessages.value = _allMessages.value + userMsg
    saveMessageToFirestore(userMsg)
  }

  fun declineConnectRequest(currentUserId: String, currentUserName: String, partnerProfileId: String) {
    val effCurrentId = currentUserId.ifBlank { "p2" }
    val effCurrentName = currentUserName.ifBlank { "You" }

    val partnerProfile = _profiles.value.firstOrNull { it.id == partnerProfileId }
    val partnerName = partnerProfile?.name ?: "Member"

    _interestRequests.value = _interestRequests.value.map { req ->
      if ((req.senderId == partnerProfileId && req.receiverId == effCurrentId) ||
          (req.senderName.equals(partnerName, ignoreCase = true) && req.receiverName.equals(effCurrentName, ignoreCase = true))) {
        req.copy(status = "DECLINED")
      } else {
        req
      }
    }
  }

  private fun saveInterestToFirestore(req: InterestRequest) {
    try {
      val dataMap = mapOf(
        "id" to req.id,
        "senderId" to req.senderId,
        "senderName" to req.senderName,
        "receiverId" to req.receiverId,
        "receiverName" to req.receiverName,
        "status" to req.status,
        "timestamp" to req.timestamp
      )
      FirebaseFirestore.getInstance().collection("InterestRequest").document(req.id).set(dataMap)
      val firestore = getFirestoreInstance()
      firestore.collection("tantimatrimony_InterestRequest").document(req.id).set(dataMap)
    } catch (e: Exception) {
      Log.e(TAG, "Firestore save InterestRequest failed", e)
    }
  }

  fun getReceivedInterestsForUser(currentUserId: String, currentUserName: String): List<Pair<MatrimonyProfile, InterestRequest>> {
    val reqs = _interestRequests.value.filter { req ->
      req.status == "PENDING" &&
        ((currentUserId.isNotBlank() && req.receiverId == currentUserId) ||
         (currentUserName.isNotBlank() && req.receiverName.equals(currentUserName, ignoreCase = true)))
    }

    return reqs.mapNotNull { req ->
      val partnerProfile = _profiles.value.firstOrNull { p ->
        (req.senderId.isNotBlank() && p.id == req.senderId) ||
          (req.senderName.isNotBlank() && p.name.equals(req.senderName, ignoreCase = true))
      } ?: MatrimonyProfile(
        id = req.senderId.ifBlank { "p_${req.senderName.lowercase().replace(" ", "_")}" },
        name = req.senderName.ifBlank { "Member" },
        gender = "Female",
        location = "Patna, Bihar",
        verified = true,
        photoPlaceholder = req.senderName.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("").uppercase().ifBlank { "M" }
      )
      Pair(partnerProfile, req)
    }.sortedByDescending { it.second.timestamp }
  }

  fun getSentInterestsForUser(currentUserId: String, currentUserName: String): List<Pair<MatrimonyProfile, InterestRequest>> {
    val reqs = _interestRequests.value.filter { req ->
      req.status == "PENDING" &&
        ((currentUserId.isNotBlank() && req.senderId == currentUserId) ||
         (currentUserName.isNotBlank() && req.senderName.equals(currentUserName, ignoreCase = true)))
    }

    return reqs.mapNotNull { req ->
      val partnerProfile = _profiles.value.firstOrNull { p ->
        (req.receiverId.isNotBlank() && p.id == req.receiverId) ||
          (req.receiverName.isNotBlank() && p.name.equals(req.receiverName, ignoreCase = true))
      } ?: MatrimonyProfile(
        id = req.receiverId.ifBlank { "p_${req.receiverName.lowercase().replace(" ", "_")}" },
        name = req.receiverName.ifBlank { "Member" },
        gender = "Female",
        location = "Patna, Bihar",
        verified = true,
        photoPlaceholder = req.receiverName.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("").uppercase().ifBlank { "M" }
      )
      Pair(partnerProfile, req)
    }.sortedByDescending { it.second.timestamp }
  }

  fun addMessage(
    senderId: String,
    senderName: String,
    receiverId: String,
    receiverName: String,
    text: String
  ) {
    val effSenderId = senderId.ifBlank { "p2" }
    val effSenderName = senderName.ifBlank { "You" }
    val effReceiverId = receiverId.ifBlank { "p1" }
    val effReceiverName = receiverName.ifBlank { "Match" }

    val userMsg = ChatMessage(
      id = "msg_${System.currentTimeMillis()}",
      senderId = effSenderId,
      senderName = effSenderName,
      receiverId = effReceiverId,
      receiverName = effReceiverName,
      profileId = effReceiverId,
      message = text,
      timestamp = System.currentTimeMillis(),
      isFromMe = true
    )

    val replyMsg = ChatMessage(
      id = "msg_reply_${System.currentTimeMillis() + 1000}",
      senderId = effReceiverId,
      senderName = effReceiverName,
      receiverId = effSenderId,
      receiverName = effSenderName,
      profileId = effSenderId,
      message = "Thanks for your message! I will discuss this with my family and get back to you soon.",
      timestamp = System.currentTimeMillis() + 1000,
      isFromMe = false
    )

    _allMessages.value = _allMessages.value + listOf(userMsg, replyMsg)

    saveMessageToFirestore(userMsg)
    saveMessageToFirestore(replyMsg)
  }

  private fun saveMessageToFirestore(msg: ChatMessage) {
    try {
      val dataMap = mapOf(
        "id" to msg.id,
        "senderId" to msg.senderId,
        "senderName" to msg.senderName,
        "receiverId" to msg.receiverId,
        "receiverName" to msg.receiverName,
        "profileId" to msg.profileId,
        "message" to msg.message,
        "timestamp" to msg.timestamp,
        "isFromMe" to msg.isFromMe
      )
      FirebaseFirestore.getInstance().collection("ChatMessage").document(msg.id).set(dataMap)
      val firestore = getFirestoreInstance()
      firestore.collection(CHAT_COLLECTION).document(msg.id).set(dataMap)
      firestore.collection(FIRESTORE_DATABASE_NAME).document("data").collection("ChatMessage").document(msg.id).set(dataMap)
    } catch (e: Exception) {
      Log.e(TAG, "Firestore save ChatMessage failed", e)
    }
  }

  fun getConversationsForUser(currentUserId: String, currentUserName: String): List<Pair<MatrimonyProfile, ChatMessage>> {
    val msgs = _allMessages.value
    if (msgs.isEmpty()) return emptyList()

    val conversations = mutableMapOf<String, ChatMessage>()
    val partnerProfiles = mutableMapOf<String, MatrimonyProfile>()

    for (msg in msgs) {
      val isMeSender = (currentUserId.isNotBlank() && msg.senderId == currentUserId) ||
        (currentUserName.isNotBlank() && msg.senderName.equals(currentUserName, ignoreCase = true))
      val isMeReceiver = (currentUserId.isNotBlank() && msg.receiverId == currentUserId) ||
        (currentUserName.isNotBlank() && msg.receiverName.equals(currentUserName, ignoreCase = true))

      val partnerId: String
      val partnerName: String

      if (isMeSender) {
        partnerId = msg.receiverId.ifBlank { msg.profileId }
        partnerName = msg.receiverName
      } else if (isMeReceiver) {
        partnerId = msg.senderId.ifBlank { msg.profileId }
        partnerName = msg.senderName
      } else {
        partnerId = msg.profileId.ifBlank { msg.senderId }
        partnerName = msg.senderName
      }

      if (partnerId.isBlank() && partnerName.isBlank()) continue

      val existingProfile = _profiles.value.firstOrNull { p ->
        (partnerId.isNotBlank() && p.id == partnerId) ||
          (partnerName.isNotBlank() && p.name.equals(partnerName, ignoreCase = true))
      } ?: MatrimonyProfile(
        id = partnerId.ifBlank { "p_${partnerName.lowercase().replace(" ", "_")}" },
        name = partnerName.ifBlank { "Member" },
        gender = "Female",
        location = "Patna, Bihar",
        verified = true,
        photoPlaceholder = partnerName.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("").uppercase().ifBlank { "M" }
      )

      val pKey = existingProfile.id.ifBlank { existingProfile.name }
      partnerProfiles[pKey] = existingProfile

      val prevMsg = conversations[pKey]
      if (prevMsg == null || msg.timestamp > prevMsg.timestamp) {
        conversations[pKey] = msg
      }
    }

    return conversations.mapNotNull { (key, lastMsg) ->
      val profile = partnerProfiles[key]
      if (profile != null) Pair(profile, lastMsg) else null
    }.sortedByDescending { it.second.timestamp }
  }

  fun getMessagesBetween(user1Id: String, user2Id: String, user1Name: String = "", user2Name: String = ""): List<ChatMessage> {
    return _allMessages.value.filter { msg ->
      val match1 = (msg.senderId == user1Id && msg.receiverId == user2Id) || (msg.senderId == user2Id && msg.receiverId == user1Id)
      val match2 = (msg.profileId == user2Id && user1Id.isNotBlank()) || (msg.profileId == user1Id && user2Id.isNotBlank())
      val matchName1 = user1Name.isNotBlank() && user2Name.isNotBlank() &&
        ((msg.senderName.equals(user1Name, ignoreCase = true) && msg.receiverName.equals(user2Name, ignoreCase = true)) ||
         (msg.senderName.equals(user2Name, ignoreCase = true) && msg.receiverName.equals(user1Name, ignoreCase = true)))
      val matchName2 = user2Name.isNotBlank() && (msg.senderName.equals(user2Name, ignoreCase = true) || msg.receiverName.equals(user2Name, ignoreCase = true) || msg.profileId == user2Id)

      match1 || match2 || matchName1 || matchName2
    }.map { msg ->
      val isMe = if (user1Id.isNotBlank()) {
        msg.senderId == user1Id
      } else if (user1Name.isNotBlank()) {
        msg.senderName.equals(user1Name, ignoreCase = true)
      } else {
        msg.isFromMe
      }
      msg.copy(isFromMe = isMe)
    }.sortedBy { it.timestamp }
  }

  fun addProfile(profile: MatrimonyProfile) {
    _profiles.value = listOf(profile) + _profiles.value
  }

  fun submitVerification(fullName: String, aadhaar: String, gotra: String, aadhaarDocUrl: String = "") {
    val cleanAadhaar = aadhaar.filter { it.isDigit() }
    val maskedAadhaar = if (cleanAadhaar.length >= 4) "XXXX-XXXX-" + cleanAadhaar.takeLast(4) else "XXXX-XXXX-9012"

    val newReq = VerificationRequest(
      id = "v_${System.currentTimeMillis()}",
      fullName = fullName,
      aadhaarNumber = maskedAadhaar,
      gotra = gotra,
      status = "Verified ✓",
      aadhaarDocUrl = aadhaarDocUrl,
      submittedAt = System.currentTimeMillis()
    )
    _verifications.value = listOf(newReq) + _verifications.value
    _profiles.value = _profiles.value.map {
      if (it.name.equals(fullName, ignoreCase = true) || fullName.isBlank()) it.copy(verified = true)
      else it
    }

    try {
      val dataMap = mapOf(
        "id" to newReq.id,
        "fullName" to newReq.fullName,
        "aadhaarNumber" to newReq.aadhaarNumber,
        "gotra" to newReq.gotra,
        "status" to newReq.status,
        "aadhaarDocUrl" to newReq.aadhaarDocUrl,
        "submittedAt" to newReq.submittedAt
      )
      FirebaseFirestore.getInstance().collection("VerificationRequest").document(newReq.id).set(dataMap)
      val firestore = getFirestoreInstance()
      firestore.collection(VERIFICATION_COLLECTION).document(newReq.id).set(dataMap)
      firestore.collection(FIRESTORE_DATABASE_NAME).document("data").collection("VerificationRequest").document(newReq.id).set(dataMap)
    } catch (e: Exception) {
      Log.e(TAG, "Firestore save VerificationRequest failed", e)
    }
  }

  fun postCommunityEvent(event: CommunityEvent) {
    val effEvent = if (event.id.isBlank()) event.copy(id = "event_${System.currentTimeMillis()}") else event
    _communityEvents.value = listOf(effEvent) + _communityEvents.value.filter { it.id != effEvent.id }

    try {
      val dataMap = mapOf(
        "id" to effEvent.id,
        "title" to effEvent.title,
        "agentName" to effEvent.agentName,
        "agentId" to effEvent.agentId,
        "startDate" to effEvent.startDate,
        "endDate" to effEvent.endDate,
        "state" to effEvent.state,
        "district" to effEvent.district,
        "venueAddress" to effEvent.venueAddress,
        "location" to effEvent.location,
        "details" to effEvent.details,
        "timestamp" to effEvent.timestamp
      )

      val defaultDb = FirebaseFirestore.getInstance()
      defaultDb.collection("CommunityEvent").document(effEvent.id).set(dataMap)

      val namedDb = getFirestoreInstance()
      namedDb.collection("tantimatrimony_CommunityEvent").document(effEvent.id).set(dataMap)
      namedDb.collection(FIRESTORE_DATABASE_NAME).document("data").collection("CommunityEvent").document(effEvent.id).set(dataMap)

      Log.d(TAG, "CommunityEvent ${effEvent.id} saved to Firestore DB")
    } catch (e: Exception) {
      Log.e(TAG, "Firestore save CommunityEvent failed", e)
    }
  }

  fun deleteCommunityEvent(eventId: String) {
    if (eventId.isNotBlank()) deletedEventIds.add(eventId)

    _communityEvents.value = _communityEvents.value.filter { it.id != eventId && !deletedEventIds.contains(it.id) }

    try {
      val defaultDb = FirebaseFirestore.getInstance()
      defaultDb.collection("CommunityEvent").document(eventId).delete()

      val namedDb = getFirestoreInstance()
      namedDb.collection("tantimatrimony_CommunityEvent").document(eventId).delete()
      namedDb.collection(FIRESTORE_DATABASE_NAME).document("data").collection("CommunityEvent").document(eventId).delete()

      Log.d(TAG, "CommunityEvent $eventId deleted from Firestore DB")
    } catch (e: Exception) {
      Log.e(TAG, "Delete CommunityEvent failed", e)
    }
  }

  fun submitUserApprovalRequest(req: UserApprovalRequest) {
    try {
      val dataMap = mapOf(
        "id" to req.id,
        "userId" to req.userId,
        "userName" to req.userName,
        "userRole" to req.userRole,
        "contactNumber" to req.contactNumber,
        "location" to req.location,
        "gotra" to req.gotra,
        "photoUrl" to req.photoUrl,
        "isApproved" to req.isApproved,
        "approvalFlag" to req.isApproved,
        "status" to req.status,
        "submittedAt" to req.submittedAt
      )

      val defaultDb = FirebaseFirestore.getInstance()
      defaultDb.collection("TantiUserApproval").document(req.id).set(dataMap)

      val namedDb = getFirestoreInstance()
      namedDb.collection(USER_APPROVAL_COLLECTION).document(req.id).set(dataMap)
      namedDb.collection(FIRESTORE_DATABASE_NAME).document("data").collection("TantiUserApproval").document(req.id).set(dataMap)

      Log.d(TAG, "UserApprovalRequest ${req.id} saved to TantiUserApproval Firestore DB")
    } catch (e: Exception) {
      Log.e(TAG, "Firestore save UserApprovalRequest failed", e)
    }
  }

  private fun initialCommunityEvents() = listOf(
    CommunityEvent(
      id = "e_1",
      title = "Tanti Samaj Annual Vivah Sammelan",
      agentName = "Pandit Ramchandra Tanti",
      startDate = "15/12/2024 • 10:00 AM",
      endDate = "15/12/2024 • 06:00 PM",
      state = "Bihar",
      district = "Patna",
      venueAddress = "Bhagalpur & Patna Tanti Samaj Hall",
      location = "Bhagalpur & Patna, Bihar",
      details = "Family introductions, verified profile exchanges, and free kundali matching consultation.",
      timestamp = System.currentTimeMillis() - 86400000
    )
  )

  private fun initialInterestRequests() = listOf(
    InterestRequest(
      id = "ir_1",
      senderId = "p3",
      senderName = "Anjali Tanti",
      receiverId = "p2",
      receiverName = "Rohit Tanti",
      status = "PENDING",
      timestamp = System.currentTimeMillis() - 7200000
    )
  )

  private fun initialProfiles() = listOf(
    MatrimonyProfile(
      id = "p1",
      name = "Pooja Tanti",
      age = 25,
      dateOfBirth = "12/04/1999",
      gender = "Female",
      contactNumber = "+91 98350 11111",
      gotra = "Kashyap",
      community = "Tanti Samaj",
      subCaste = "Pan / Swasi",
      profession = "Software Engineer",
      companyName = "TCS / Tech Mahindra",
      jobState = "Bihar",
      jobDistrict = "Patna",
      education = "B.Tech (CSE)",
      collegeName = "Patna University / NIT",
      jobNature = "Private Sector Job",
      state = "Bihar",
      district = "Patna",
      villageTown = "Kankarbagh, Patna",
      location = "Patna, Bihar",
      income = "10 - 15 LPA",
      height = "5'5\"",
      weightKg = "55",
      complexion = "Fair",
      bloodGroup = "B+",
      disability = "None",
      motherTongue = "Hindi",
      diet = "Vegetarian",
      maritalStatus = "Never Married",
      bio = "Looking for a well-settled, cultured partner from Tanti community who respects family values and has modern outlook.",
      fatherName = "Shri Devendra Tanti",
      fatherOccupation = "Government Employee",
      motherName = "Smt. Manju Tanti",
      motherOccupation = "Homemaker",
      marriedBrothers = "1",
      unmarriedBrothers = "0",
      marriedSisters = "0",
      unmarriedSisters = "0",
      familyDetails = "Father: Government Employee, Mother: Homemaker, 1 Elder Brother (Married). Highly respected family in Patna.",
      propertyDetails = "Own House (Pucca) in Patna • Four Wheeler & Car",
      verified = true,
      photoPlaceholder = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
      kundaliMatchScore = 92
    ),
    MatrimonyProfile(
      id = "p2",
      name = "Rohit Tanti",
      age = 28,
      dateOfBirth = "15/08/1996",
      gender = "Male",
      contactNumber = "+91 98350 22222",
      gotra = "Sandilya",
      community = "Tanti Samaj",
      subCaste = "Tanti Weaver / Merchant",
      profession = "Textile Business Owner",
      companyName = "Bhagalpur Silk & Fabrics Ltd",
      jobState = "Bihar",
      jobDistrict = "Bhagalpur",
      education = "MBA (Finance)",
      collegeName = "XLRI Jamshedpur",
      jobNature = "Self Employed / Business",
      state = "Bihar",
      district = "Bhagalpur",
      villageTown = "Nathnagar, Bhagalpur",
      location = "Bhagalpur, Bihar",
      income = "15+ LPA",
      height = "5'10\"",
      weightKg = "70",
      complexion = "Wheatish",
      bloodGroup = "O+",
      disability = "None",
      motherTongue = "Hindi",
      diet = "Occasionally Non-Veg",
      maritalStatus = "Never Married",
      bio = "Managing family textile export business and expanding units. Looking for an educated, understanding life partner from Tanti Samaj.",
      fatherName = "Shri Jagdish Tanti",
      fatherOccupation = "Renowned Textile Merchant",
      motherName = "Smt. Sharda Tanti",
      motherOccupation = "School Teacher",
      marriedBrothers = "0",
      unmarriedBrothers = "0",
      marriedSisters = "0",
      unmarriedSisters = "1",
      familyDetails = "Father: Renowned Textile Merchant, Mother: Teacher, 1 Younger Sister studying Medicine.",
      propertyDetails = "Ancestral House & Commercial Land in Bhagalpur • Car & Two Wheeler",
      verified = true,
      photoPlaceholder = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80",
      kundaliMatchScore = 88
    ),
    MatrimonyProfile(
      id = "p3",
      name = "Anjali Tanti",
      age = 24,
      dateOfBirth = "20/11/2000",
      gender = "Female",
      contactNumber = "+91 98350 33333",
      gotra = "Bharadwaj",
      community = "Tanti Samaj",
      subCaste = "Pan / Swasi",
      profession = "Govt Bank Officer",
      companyName = "State Bank of India",
      jobState = "Jharkhand",
      jobDistrict = "Ranchi",
      education = "M.Com, PO Bank",
      collegeName = "Ranchi Women's College",
      jobNature = "PSU / Bank Job",
      state = "Jharkhand",
      district = "Ranchi",
      villageTown = "Harmu, Ranchi",
      location = "Ranchi, Jharkhand",
      income = "8 - 12 LPA",
      height = "5'4\"",
      weightKg = "52",
      complexion = "Fair",
      bloodGroup = "A+",
      disability = "None",
      motherTongue = "Hindi",
      diet = "Vegetarian",
      maritalStatus = "Never Married",
      bio = "Working as PO in nationalized bank. Fond of classical music, painting, and traditional Indian culture.",
      fatherName = "Shri Shambhu Tanti",
      fatherOccupation = "Bank Manager (Retd.)",
      motherName = "Smt. Asha Tanti",
      motherOccupation = "Homemaker",
      marriedBrothers = "1",
      unmarriedBrothers = "0",
      marriedSisters = "0",
      unmarriedSisters = "0",
      familyDetails = "Father: Bank Manager (Retd.), Mother: Homemaker. Joint Family with strong ethical values.",
      propertyDetails = "Apartment Owner in Ranchi • Car",
      verified = true,
      photoPlaceholder = "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=400&q=80",
      kundaliMatchScore = 95
    ),
    MatrimonyProfile(
      id = "p4",
      name = "Amit Tanti",
      age = 30,
      dateOfBirth = "05/01/1994",
      gender = "Male",
      contactNumber = "+91 98350 44444",
      gotra = "Vashistha",
      community = "Tanti Samaj",
      subCaste = "Patre / Tanti",
      profession = "Senior Mechanical Engineer",
      companyName = "Tata Steel / L&T",
      jobState = "West Bengal",
      jobDistrict = "Kolkata",
      education = "B.Tech (Mechanical)",
      collegeName = "Jadavpur University",
      jobNature = "Private Sector Job",
      state = "West Bengal",
      district = "Kolkata",
      villageTown = "Salt Lake, Kolkata",
      location = "Kolkata, West Bengal",
      income = "14 - 18 LPA",
      height = "5'11\"",
      weightKg = "74",
      complexion = "Wheatish",
      bloodGroup = "O+",
      disability = "None",
      motherTongue = "Bengali",
      diet = "Non-Vegetarian",
      maritalStatus = "Never Married",
      bio = "Working with a multinational manufacturing firm. Believes in mutual respect, simple living, and high thinking.",
      fatherName = "Shri Biren Tanti",
      fatherOccupation = "Businessman",
      motherName = "Smt. Gita Tanti",
      motherOccupation = "Homemaker",
      marriedBrothers = "0",
      unmarriedBrothers = "0",
      marriedSisters = "0",
      unmarriedSisters = "0",
      familyDetails = "Father: Businessman in Kolkata, Mother: Homemaker. Single child family.",
      propertyDetails = "3BHK Flat in Kolkata • Honda City Car",
      verified = true,
      photoPlaceholder = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=400&q=80",
      kundaliMatchScore = 82
    ),
    MatrimonyProfile(
      id = "p5",
      name = "Sneha Tanti",
      age = 26,
      dateOfBirth = "10/06/1998",
      gender = "Female",
      contactNumber = "+91 98350 55555",
      gotra = "Kausik",
      community = "Tanti Samaj",
      subCaste = "Pan / Swasi",
      profession = "School Teacher",
      companyName = "Kendriya Vidyalaya",
      jobState = "Assam",
      jobDistrict = "Guwahati",
      education = "B.Ed, M.Sc (Physics)",
      collegeName = "Guwahati University",
      jobNature = "Government Job",
      state = "Assam",
      district = "Guwahati",
      villageTown = "Dispur, Guwahati",
      location = "Guwahati, Assam",
      income = "5 - 8 LPA",
      height = "5'3\"",
      weightKg = "50",
      complexion = "Fair",
      bloodGroup = "AB+",
      disability = "None",
      motherTongue = "Assamese",
      diet = "Vegetarian",
      maritalStatus = "Never Married",
      bio = "Passionate educator loving children and literature. Looking for a caring partner from Tanti community.",
      fatherName = "Dr. Mukul Tanti",
      fatherOccupation = "University Professor",
      motherName = "Dr. Anita Tanti",
      motherOccupation = "Medical Doctor",
      marriedBrothers = "0",
      unmarriedBrothers = "0",
      marriedSisters = "1",
      unmarriedSisters = "0",
      familyDetails = "Father: Professor, Mother: Doctor, 1 Married Sister in Guwahati.",
      propertyDetails = "Own House in Guwahati • Two Wheeler",
      verified = false,
      photoPlaceholder = "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=400&q=80",
      kundaliMatchScore = 79
    ),
    MatrimonyProfile(
      id = "p6",
      name = "Vikash Tanti",
      age = 29,
      dateOfBirth = "18/02/1995",
      gender = "Male",
      contactNumber = "+91 98350 66666",
      gotra = "Kashyap",
      community = "Tanti Samaj",
      subCaste = "Tanti Das",
      profession = "Chartered Accountant",
      companyName = "Ernst & Young (EY)",
      jobState = "Delhi NCR",
      jobDistrict = "Gurugram",
      education = "CA, B.Com (Hons)",
      collegeName = "Delhi University (SRCC)",
      jobNature = "Private Sector Job",
      state = "Delhi NCR",
      district = "New Delhi",
      villageTown = "Dwarka, Delhi",
      location = "Delhi NCR",
      income = "20+ LPA",
      height = "6'0\"",
      weightKg = "76",
      complexion = "Wheatish",
      bloodGroup = "B+",
      disability = "None",
      motherTongue = "Hindi",
      diet = "Occasionally Non-Veg",
      maritalStatus = "Never Married",
      bio = "Practicing CA with top firm in Delhi. Fitness enthusiast and loves travelling with family.",
      fatherName = "Shri R.K. Tanti",
      fatherOccupation = "Senior Advocate",
      motherName = "Smt. Rekha Tanti",
      motherOccupation = "Homemaker",
      marriedBrothers = "0",
      unmarriedBrothers = "1",
      marriedSisters = "0",
      unmarriedSisters = "0",
      familyDetails = "Father: Senior Advocate, Mother: Homemaker, 1 Younger Brother preparing for UPSC.",
      propertyDetails = "Flat in Delhi & House in Patna • Hyundai Creta Car",
      verified = true,
      photoPlaceholder = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=400&q=80",
      kundaliMatchScore = 90
    )
  )

  private fun initialAgents() = listOf(
    AgentDetail(
      id = "a1",
      agentName = "Pandit Ramchandra Tanti",
      bureauName = "Tanti Samaj Shadi & Vivah Kendra",
      location = "Bhagalpur & Patna, Bihar",
      phone = "+91 98351 23456",
      whatsapp = "+919835123456",
      experienceYears = 22,
      totalMatches = 1450,
      verifiedB2B = true,
      specialization = "Traditional Gotra Matching & Verified Families",
      bio = "Serving the Tanti community for over two decades with 100% verified background checks, horoscope matching, and personal matchmaking assistance."
    ),
    AgentDetail(
      id = "a2",
      agentName = "Smt. Shanti Devi Tanti",
      bureauName = "Maa Mangala Tanti Rishta Bureau",
      location = "Ranchi & Jamshedpur, Jharkhand",
      phone = "+91 94311 88990",
      whatsapp = "+919431188990",
      experienceYears = 15,
      totalMatches = 820,
      verifiedB2B = true,
      specialization = "Professional & Govt Job Matches",
      bio = "Specialized in finding qualified matches for doctors, engineers, and government servants within the Tanti community."
    ),
    AgentDetail(
      id = "a3",
      agentName = "Shri Basant Kumar Tanti",
      bureauName = "Shri Krishna Tanti Vivah Seva",
      location = "Kolkata & Asansol, West Bengal",
      phone = "+91 98300 44556",
      whatsapp = "+919830044556",
      experienceYears = 18,
      totalMatches = 960,
      verifiedB2B = true,
      specialization = "Business & Elite Families",
      bio = "Trusted community matchmaker connecting business families across West Bengal, Bihar, and Assam."
    )
  )

  private fun initialMessagesList() = listOf(
    ChatMessage(
      id = "m1",
      senderId = "p1",
      senderName = "Pooja Tanti",
      receiverId = "p2",
      receiverName = "Rohit Tanti",
      profileId = "p2",
      message = "Namaste! Thank you for showing interest in my profile.",
      timestamp = System.currentTimeMillis() - 3600000,
      isFromMe = false
    ),
    ChatMessage(
      id = "m2",
      senderId = "p2",
      senderName = "Rohit Tanti",
      receiverId = "p1",
      receiverName = "Pooja Tanti",
      profileId = "p1",
      message = "Namaste Pooja ji. Your profile details matched well. Would love to connect further.",
      timestamp = System.currentTimeMillis() - 1800000,
      isFromMe = true
    )
  )

  private fun initialVerifications() = listOf(
    VerificationRequest(
      id = "v1",
      fullName = "Pooja Tanti",
      aadhaarNumber = "XXXX-XXXX-4521",
      gotra = "Kashyap",
      status = "Verified",
      submittedAt = System.currentTimeMillis() - 50000000
    )
  )
}
