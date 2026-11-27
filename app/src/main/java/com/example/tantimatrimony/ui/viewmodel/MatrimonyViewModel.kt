package com.example.tantimatrimony.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.tantimatrimony.data.MatrimonyRepository
import com.example.tantimatrimony.model.*
import com.example.tantimatrimony.util.MatrimonyNotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*

class MatrimonyViewModel : ViewModel() {
  private val repository = MatrimonyRepository()

  val profiles: StateFlow<List<MatrimonyProfile>> = repository.profiles
  val agents: StateFlow<List<AgentDetail>> = repository.agents
  val messages: StateFlow<Map<String, List<ChatMessage>>> = repository.messages
  val verifications: StateFlow<List<VerificationRequest>> = repository.verifications

  val selectedUserRole = MutableStateFlow<UserRole?>(null)
  val isRegistered = MutableStateFlow(false)
  val currentRegisteredName = MutableStateFlow("")

  val registeredMaleUser = MutableStateFlow<MaleUser?>(null)
  val registeredFemaleUser = MutableStateFlow<FemaleUser?>(null)
  val registeredAgentUser = MutableStateFlow<AgentUser?>(null)

  val selectedLanguage = MutableStateFlow("English")
  val hasSelectedLanguage = MutableStateFlow(false)

  val hasChosenUserType = MutableStateFlow(false)
  val isExistingUser = MutableStateFlow(false)

  val searchQuery = MutableStateFlow("")
  val selectedGenderFilter = MutableStateFlow("All")
  val selectedGotraFilter = MutableStateFlow("All")
  val verifiedOnlyFilter = MutableStateFlow(false)
  val shortlistedOnlyFilter = MutableStateFlow(false)

  val currentUserId: String
    get() = when (selectedUserRole.value) {
      UserRole.MALE -> registeredMaleUser.value?.id ?: "p2"
      UserRole.FEMALE -> registeredFemaleUser.value?.id ?: "p1"
      UserRole.AGENT -> registeredAgentUser.value?.id ?: "a1"
      null -> "p2"
    }

  val currentUserName: String
    get() = when (selectedUserRole.value) {
      UserRole.MALE -> registeredMaleUser.value?.name?.ifBlank { "Rohit Tanti" } ?: "Rohit Tanti"
      UserRole.FEMALE -> registeredFemaleUser.value?.name?.ifBlank { "Pooja Tanti" } ?: "Pooja Tanti"
      UserRole.AGENT -> registeredAgentUser.value?.agentName?.ifBlank { "Pandit Ramchandra Tanti" } ?: "Pandit Ramchandra Tanti"
      null -> currentRegisteredName.value.ifBlank { "Rohit Tanti" }
    }

  val userConversations: StateFlow<List<Pair<MatrimonyProfile, ChatMessage>>> =
    combine(
      repository.allMessages,
      repository.profiles,
      selectedUserRole,
      registeredMaleUser,
      registeredFemaleUser
    ) { flowArray: Array<Any?> ->
      repository.getConversationsForUser(currentUserId, currentUserName)
    }.stateIn(
      scope = CoroutineScope(Dispatchers.Default),
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  val requestsReceivedList: StateFlow<List<Pair<MatrimonyProfile, InterestRequest>>> =
    combine(
      repository.interestRequests,
      repository.profiles,
      selectedUserRole,
      registeredMaleUser,
      registeredFemaleUser
    ) { flowArray: Array<Any?> ->
      repository.getReceivedInterestsForUser(currentUserId, currentUserName)
    }.stateIn(
      scope = CoroutineScope(Dispatchers.Default),
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  val requestsSentList: StateFlow<List<Pair<MatrimonyProfile, InterestRequest>>> =
    combine(
      repository.interestRequests,
      repository.profiles,
      selectedUserRole,
      registeredMaleUser,
      registeredFemaleUser
    ) { flowArray: Array<Any?> ->
      repository.getSentInterestsForUser(currentUserId, currentUserName)
    }.stateIn(
      scope = CoroutineScope(Dispatchers.Default),
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  @Suppress("UNCHECKED_CAST")
  val filteredProfiles: StateFlow<List<MatrimonyProfile>> =
    combine(
      profiles,
      searchQuery,
      selectedGenderFilter,
      selectedUserRole,
      verifiedOnlyFilter,
      shortlistedOnlyFilter
    ) { flowArray: Array<Any?> ->
      val list = flowArray[0] as List<MatrimonyProfile>
      val query = flowArray[1] as String
      val genderFilter = flowArray[2] as String
      val role = flowArray[3] as UserRole?
      val verifiedOnly = flowArray[4] as Boolean
      val shortlistedOnly = flowArray[5] as Boolean

      list.filter { p ->
        val matchesQuery =
          query.isBlank() ||
            p.name.contains(query, ignoreCase = true) ||
            p.location.contains(query, ignoreCase = true) ||
            p.profession.contains(query, ignoreCase = true) ||
            p.gotra.contains(query, ignoreCase = true)

        val matchesGender = when (role) {
          UserRole.FEMALE -> p.gender.equals("Male", ignoreCase = true)
          UserRole.MALE -> p.gender.equals("Female", ignoreCase = true)
          UserRole.AGENT -> genderFilter == "All" || p.gender.equals(genderFilter, ignoreCase = true)
          null -> genderFilter == "All" || p.gender.equals(genderFilter, ignoreCase = true)
        }

        val matchesVerified = !verifiedOnly || p.verified
        val matchesShortlist = !shortlistedOnly || p.isShortlisted

        matchesQuery && matchesGender && matchesVerified && matchesShortlist
      }
    }.stateIn(
      scope = CoroutineScope(Dispatchers.Default),
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  fun selectLanguage(lang: String) {
    selectedLanguage.value = lang
    hasSelectedLanguage.value = true
  }

  fun syncWithFirestore() {
    repository.syncWithFirestore()
  }

  fun selectNewUser() {
    isExistingUser.value = false
    hasChosenUserType.value = true
  }

  fun loginExistingUser(contactNumber: String) {
    isExistingUser.value = true
    hasChosenUserType.value = true

    val cleanInput = contactNumber.trim()
    val matchedProfile = profiles.value.firstOrNull {
      it.contactNumber.contains(cleanInput, ignoreCase = true) ||
        it.activeContactNumber.contains(cleanInput, ignoreCase = true)
    }

    val matchedAgent = if (matchedProfile == null) {
      agents.value.firstOrNull {
        it.phone.contains(cleanInput, ignoreCase = true) ||
          it.whatsapp.contains(cleanInput, ignoreCase = true)
      }
    } else null

    when {
      matchedProfile != null -> {
        currentRegisteredName.value = matchedProfile.name
        if (matchedProfile.gender.equals("Female", ignoreCase = true)) {
          selectedUserRole.value = UserRole.FEMALE
          selectedGenderFilter.value = "Male" // Female users see Male profiles
          registeredFemaleUser.value = FemaleUser(
            id = matchedProfile.id,
            name = matchedProfile.name,
            contactNumber = cleanInput,
            gender = "Female",
            gotra = matchedProfile.gotra,
            subCaste = matchedProfile.subCaste,
            dateOfBirth = matchedProfile.dateOfBirth,
            age = matchedProfile.age,
            profession = matchedProfile.profession,
            education = matchedProfile.education,
            jobNature = matchedProfile.jobNature,
            state = matchedProfile.state,
            district = matchedProfile.district,
            location = matchedProfile.location,
            income = matchedProfile.income,
            height = matchedProfile.height,
            maritalStatus = matchedProfile.maritalStatus,
            agentBrokerName = matchedProfile.agentBrokerName,
            agentContactNumber = matchedProfile.agentContactNumber,
            isAgentManaged = matchedProfile.isAgentManaged,
            bio = matchedProfile.bio,
            familyDetails = matchedProfile.familyDetails,
            verified = matchedProfile.verified
          )
        } else {
          selectedUserRole.value = UserRole.MALE
          selectedGenderFilter.value = "Female" // Male users see Female profiles
          registeredMaleUser.value = MaleUser(
            id = matchedProfile.id,
            name = matchedProfile.name,
            contactNumber = cleanInput,
            gender = "Male",
            gotra = matchedProfile.gotra,
            subCaste = matchedProfile.subCaste,
            dateOfBirth = matchedProfile.dateOfBirth,
            age = matchedProfile.age,
            profession = matchedProfile.profession,
            education = matchedProfile.education,
            jobNature = matchedProfile.jobNature,
            state = matchedProfile.state,
            district = matchedProfile.district,
            location = matchedProfile.location,
            income = matchedProfile.income,
            height = matchedProfile.height,
            maritalStatus = matchedProfile.maritalStatus,
            agentBrokerName = matchedProfile.agentBrokerName,
            agentContactNumber = matchedProfile.agentContactNumber,
            isAgentManaged = matchedProfile.isAgentManaged,
            bio = matchedProfile.bio,
            familyDetails = matchedProfile.familyDetails,
            verified = matchedProfile.verified
          )
        }
      }
      matchedAgent != null -> {
        currentRegisteredName.value = matchedAgent.agentName
        selectedUserRole.value = UserRole.AGENT
        selectedGenderFilter.value = "All"
        registeredAgentUser.value = AgentUser(
          id = matchedAgent.id,
          agentName = matchedAgent.agentName,
          bureauName = matchedAgent.bureauName,
          phone = matchedAgent.phone,
          whatsapp = matchedAgent.whatsapp,
          state = matchedAgent.state,
          location = matchedAgent.location,
          experienceYears = matchedAgent.experienceYears,
          totalMatches = matchedAgent.totalMatches,
          successfulWeddings = matchedAgent.successfulWeddings,
          feesCharged = matchedAgent.feesCharged,
          specialization = matchedAgent.specialization,
          bio = matchedAgent.bio,
          verifiedB2B = matchedAgent.verifiedB2B
        )
      }
      else -> {
        val newId = "male_${System.currentTimeMillis()}"
        val defaultName = "Tanti Member"
        currentRegisteredName.value = defaultName
        selectedUserRole.value = UserRole.MALE
        selectedGenderFilter.value = "Female"
        val newUser = MaleUser(
          id = newId,
          name = defaultName,
          contactNumber = cleanInput,
          gender = "Male"
        )
        val savedUser = repository.saveMaleUser(newUser)
        registeredMaleUser.value = savedUser
      }
    }
    isRegistered.value = true
  }

  fun resetUserTypeSelection() {
    hasChosenUserType.value = false
    isExistingUser.value = false
  }

  fun selectRole(role: UserRole) {
    selectedUserRole.value = role
    when (role) {
      UserRole.MALE -> selectedGenderFilter.value = "Female"
      UserRole.FEMALE -> selectedGenderFilter.value = "Male"
      UserRole.AGENT -> selectedGenderFilter.value = "All"
    }
  }

  fun registerMaleUser(user: MaleUser) {
    val savedUser = repository.saveMaleUser(user)
    currentRegisteredName.value = savedUser.name
    selectedUserRole.value = UserRole.MALE
    selectedGenderFilter.value = "Female" // Male sees Female profiles
    registeredMaleUser.value = savedUser
    registeredFemaleUser.value = null
    registeredAgentUser.value = null
    isRegistered.value = true
  }

  fun registerFemaleUser(user: FemaleUser) {
    val savedUser = repository.saveFemaleUser(user)
    currentRegisteredName.value = savedUser.name
    selectedUserRole.value = UserRole.FEMALE
    selectedGenderFilter.value = "Male" // Female sees Male profiles
    registeredFemaleUser.value = savedUser
    registeredMaleUser.value = null
    registeredAgentUser.value = null
    isRegistered.value = true
  }

  fun registerAgentUser(agent: AgentUser) {
    val savedAgent = repository.saveAgentUser(agent)
    currentRegisteredName.value = savedAgent.agentName
    selectedUserRole.value = UserRole.AGENT
    selectedGenderFilter.value = "All"
    registeredAgentUser.value = savedAgent
    registeredMaleUser.value = null
    registeredFemaleUser.value = null
    isRegistered.value = true
  }

  fun resetRegistration() {
    isRegistered.value = false
    selectedUserRole.value = null
    currentRegisteredName.value = ""
    registeredMaleUser.value = null
    registeredFemaleUser.value = null
    registeredAgentUser.value = null
    hasChosenUserType.value = false
    isExistingUser.value = false
    selectedGenderFilter.value = "All"
  }

  fun deleteCurrentProfile() {
    val male = registeredMaleUser.value
    val female = registeredFemaleUser.value
    val agent = registeredAgentUser.value

    if (male != null) {
      val maleId = male.id.ifBlank {
        profiles.value.firstOrNull { it.contactNumber == male.contactNumber || (male.name.isNotBlank() && it.name.equals(male.name, ignoreCase = true)) }?.id ?: ""
      }
      repository.deleteMaleUser(maleId, male.contactNumber, male.name)
    }

    if (female != null) {
      val femaleId = female.id.ifBlank {
        profiles.value.firstOrNull { it.contactNumber == female.contactNumber || (female.name.isNotBlank() && it.name.equals(female.name, ignoreCase = true)) }?.id ?: ""
      }
      repository.deleteFemaleUser(femaleId, female.contactNumber, female.name)
    }

    if (agent != null) {
      val agentId = agent.id.ifBlank {
        agents.value.firstOrNull { it.phone == agent.phone || (agent.agentName.isNotBlank() && it.agentName.equals(agent.agentName, ignoreCase = true)) }?.id ?: ""
      }
      repository.deleteAgentUser(agentId, agent.phone, agent.agentName)
    }

    if (male == null && female == null && agent == null && currentRegisteredName.value.isNotBlank()) {
      val name = currentRegisteredName.value
      val matchedMale = profiles.value.firstOrNull { it.name.equals(name, ignoreCase = true) && it.gender.equals("Male", ignoreCase = true) }
      val matchedFemale = profiles.value.firstOrNull { it.name.equals(name, ignoreCase = true) && it.gender.equals("Female", ignoreCase = true) }
      val matchedAgent = agents.value.firstOrNull { it.agentName.equals(name, ignoreCase = true) }

      if (matchedMale != null) {
        repository.deleteMaleUser(matchedMale.id, matchedMale.contactNumber, matchedMale.name)
      }
      if (matchedFemale != null) {
        repository.deleteFemaleUser(matchedFemale.id, matchedFemale.contactNumber, matchedFemale.name)
      }
      if (matchedAgent != null) {
        repository.deleteAgentUser(matchedAgent.id, matchedAgent.phone, matchedAgent.agentName)
      }
    }

    resetRegistration()
  }

  fun toggleShortlist(profileId: String) {
    repository.toggleShortlist(profileId)
  }

  fun sendInterest(context: Context, profileId: String) {
    repository.expressInterest(currentUserId, currentUserName, profileId)
    MatrimonyNotificationHelper.showNewInterestNotification(context, currentUserName.ifBlank { "A Tanti Member" }, profileId)
  }

  fun acceptInterest(targetProfileId: String) {
    repository.acceptConnectRequest(currentUserId, currentUserName, targetProfileId)
  }

  fun declineInterest(targetProfileId: String) {
    repository.declineConnectRequest(currentUserId, currentUserName, targetProfileId)
  }

  fun getChatMessagesWith(targetProfileId: String, targetProfileName: String = ""): List<ChatMessage> {
    return repository.getMessagesBetween(
      user1Id = currentUserId,
      user2Id = targetProfileId,
      user1Name = currentUserName,
      user2Name = targetProfileName
    )
  }

  fun sendMessage(context: Context, targetProfileId: String, text: String, targetProfileName: String = "") {
    val targetName = targetProfileName.ifBlank {
      profiles.value.firstOrNull { it.id == targetProfileId }?.name ?: "Member"
    }
    repository.addMessage(
      senderId = currentUserId,
      senderName = currentUserName,
      receiverId = targetProfileId,
      receiverName = targetName,
      text = text
    )

    MatrimonyNotificationHelper.showChatMessageNotification(
      context = context,
      senderName = targetName,
      messageText = "Thanks for your message! I will discuss this with my family and get back to you soon.",
      profileId = targetProfileId
    )
  }

  val communityEvents: StateFlow<List<CommunityEvent>> = repository.communityEvents

  fun postAgentEvent(context: Context, event: CommunityEvent) {
    repository.postCommunityEvent(event)
    MatrimonyNotificationHelper.showCommunityEventNotification(
      context = context,
      agentName = event.agentName.ifBlank { "Tanti Samaj Matchmaker" },
      eventTitle = event.title,
      eventDetails = "From ${event.startDate} To ${event.endDate} @ ${event.location}. ${event.details}"
    )
  }

  fun postAgentEvent(context: Context, agentName: String, eventTitle: String, eventDetails: String) {
    val newEvent = CommunityEvent(
      title = eventTitle,
      agentName = agentName,
      details = eventDetails
    )
    postAgentEvent(context, newEvent)
  }

  fun deleteCommunityEvent(eventId: String) {
    repository.deleteCommunityEvent(eventId)
  }

  fun addProfile(profile: MatrimonyProfile) {
    repository.addProfile(profile)
  }

  fun submitVerification(fullName: String, aadhaar: String, gotra: String, aadhaarDocUrl: String = "") {
    repository.submitVerification(fullName, aadhaar, gotra, aadhaarDocUrl)

    registeredMaleUser.value = registeredMaleUser.value?.copy(verified = true)
    registeredFemaleUser.value = registeredFemaleUser.value?.copy(verified = true)
    registeredAgentUser.value = registeredAgentUser.value?.copy(verifiedB2B = true)
  }

  fun submitForApproval(context: Context, req: UserApprovalRequest) {
    repository.submitUserApprovalRequest(req)

    val launchIntent = context.packageManager.getLaunchIntentForPackage("com.example.tantiuserapproval")
      ?: context.packageManager.getLaunchIntentForPackage("com.tantiuserapproval")

    if (launchIntent != null) {
      launchIntent.putExtra("approvalId", req.id)
      launchIntent.putExtra("userName", req.userName)
      launchIntent.putExtra("userRole", req.userRole)
      try {
        context.startActivity(launchIntent)
      } catch (_: Exception) {}
    }
  }
}
