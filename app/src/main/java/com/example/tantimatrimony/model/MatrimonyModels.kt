package com.example.tantimatrimony.model

enum class UserRole {
  MALE,
  FEMALE,
  AGENT
}

data class MaleUser(
  val id: String = "",
  val name: String = "",
  val age: Int = 0,
  val dateOfBirth: String = "",
  val gender: String = "Male",
  val contactNumber: String = "",
  val agentBrokerName: String = "",
  val agentContactNumber: String = "",
  val isAgentManaged: Boolean = false,
  val gotra: String = "",
  val community: String = "Tanti Samaj",
  val subCaste: String = "Pan / Swasi",
  val profession: String = "",
  val companyName: String = "",
  val jobState: String = "Bihar",
  val jobDistrict: String = "Patna",
  val education: String = "",
  val customEducation: String = "",
  val collegeName: String = "",
  val eduState: String = "Bihar",
  val eduDistrict: String = "Patna",
  val jobNature: String = "Private",
  val state: String = "Bihar",
  val district: String = "",
  val villageTown: String = "",
  val location: String = "",
  val income: String = "",
  val height: String = "",
  val weightKg: String = "",
  val complexion: String = "Wheatish",
  val bloodGroup: String = "A+",
  val disability: String = "None",
  val motherTongue: String = "Hindi",
  val diet: String = "Occasionally Non-Veg",
  val maritalStatus: String = "Never Married",
  val bio: String = "",
  val fatherName: String = "",
  val fatherOccupation: String = "",
  val motherName: String = "",
  val motherOccupation: String = "",
  val marriedBrothers: String = "0",
  val unmarriedBrothers: String = "0",
  val marriedSisters: String = "0",
  val unmarriedSisters: String = "0",
  val familyDetails: String = "",
  val propertyDetails: String = "",
  val verified: Boolean = false,
  val isApproved: Boolean = false,
  val approvalStatus: String = "PENDING_APPROVAL",
  val photoPlaceholder: String = "",
  val createdAt: Long = System.currentTimeMillis()
) {
  fun toMatrimonyProfile(): MatrimonyProfile {
    val initials = name.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("").uppercase()
    val fullCommunity = if (subCaste.isNotBlank()) "Tanti Samaj ($subCaste)" else community
    val locParts = listOfNotNull(villageTown.takeIf { it.isNotBlank() }, district.takeIf { it.isNotBlank() }, state.takeIf { it.isNotBlank() })
    val fullLocation = if (locParts.isNotEmpty()) locParts.joinToString(", ") else location.ifBlank { state }
    val effEdu = if (education == "Other Education" && customEducation.isNotBlank()) customEducation else education
    val fullProfession = if (jobNature.isNotBlank()) "$profession ($jobNature)" else profession
    val familySummary = listOfNotNull(
      fatherName.takeIf { it.isNotBlank() }?.let { "Father: $it (${fatherOccupation.ifBlank { "Homemaker" }})" },
      motherName.takeIf { it.isNotBlank() }?.let { "Mother: $it (${motherOccupation.ifBlank { "Homemaker" }})" },
      familyDetails.takeIf { it.isNotBlank() }
    ).joinToString(" • ")

    return MatrimonyProfile(
      id = id.ifBlank { "male_${System.currentTimeMillis()}" },
      name = name,
      age = age,
      dateOfBirth = dateOfBirth,
      gender = "Male",
      contactNumber = contactNumber,
      agentBrokerName = agentBrokerName,
      agentContactNumber = agentContactNumber,
      isAgentManaged = isAgentManaged,
      gotra = gotra,
      community = fullCommunity,
      subCaste = subCaste,
      profession = fullProfession,
      companyName = companyName,
      jobState = jobState,
      jobDistrict = jobDistrict,
      education = effEdu,
      customEducation = customEducation,
      collegeName = collegeName,
      eduState = eduState,
      eduDistrict = eduDistrict,
      jobNature = jobNature,
      state = state,
      district = district,
      villageTown = villageTown,
      location = fullLocation,
      income = income,
      height = height,
      weightKg = weightKg,
      complexion = complexion,
      bloodGroup = bloodGroup,
      disability = disability,
      motherTongue = motherTongue,
      diet = diet,
      maritalStatus = maritalStatus,
      bio = bio,
      fatherName = fatherName,
      fatherOccupation = fatherOccupation,
      motherName = motherName,
      motherOccupation = motherOccupation,
      marriedBrothers = marriedBrothers,
      unmarriedBrothers = unmarriedBrothers,
      marriedSisters = marriedSisters,
      unmarriedSisters = unmarriedSisters,
      familyDetails = familySummary.ifBlank { familyDetails },
      propertyDetails = propertyDetails,
      verified = verified,
      photoPlaceholder = photoPlaceholder.ifBlank { initials.ifBlank { "MU" } },
      kundaliMatchScore = 88
    )
  }

  fun toMap(): Map<String, Any> {
    val fullLocation = if (district.isNotBlank()) "$district, $state" else location.ifBlank { state }
    return mapOf(
      "id" to id,
      "name" to name,
      "age" to age,
      "dateOfBirth" to dateOfBirth,
      "gender" to "Male",
      "contactNumber" to contactNumber,
      "agentBrokerName" to agentBrokerName,
      "agentContactNumber" to agentContactNumber,
      "isAgentManaged" to isAgentManaged,
      "gotra" to gotra,
      "community" to community,
      "subCaste" to subCaste,
      "profession" to profession,
      "companyName" to companyName,
      "jobState" to jobState,
      "jobDistrict" to jobDistrict,
      "education" to education,
      "customEducation" to customEducation,
      "collegeName" to collegeName,
      "eduState" to eduState,
      "eduDistrict" to eduDistrict,
      "jobNature" to jobNature,
      "state" to state,
      "district" to district,
      "villageTown" to villageTown,
      "location" to fullLocation,
      "income" to income,
      "height" to height,
      "weightKg" to weightKg,
      "complexion" to complexion,
      "bloodGroup" to bloodGroup,
      "disability" to disability,
      "motherTongue" to motherTongue,
      "diet" to diet,
      "maritalStatus" to maritalStatus,
      "bio" to bio,
      "fatherName" to fatherName,
      "fatherOccupation" to fatherOccupation,
      "motherName" to motherName,
      "motherOccupation" to motherOccupation,
      "marriedBrothers" to marriedBrothers,
      "unmarriedBrothers" to unmarriedBrothers,
      "marriedSisters" to marriedSisters,
      "unmarriedSisters" to unmarriedSisters,
      "familyDetails" to familyDetails,
      "propertyDetails" to propertyDetails,
      "verified" to verified,
      "photoPlaceholder" to photoPlaceholder,
      "createdAt" to createdAt
    )
  }
}

data class FemaleUser(
  val id: String = "",
  val name: String = "",
  val age: Int = 0,
  val dateOfBirth: String = "",
  val gender: String = "Female",
  val contactNumber: String = "",
  val agentBrokerName: String = "",
  val agentContactNumber: String = "",
  val isAgentManaged: Boolean = false,
  val gotra: String = "",
  val community: String = "Tanti Samaj",
  val subCaste: String = "Pan / Swasi",
  val profession: String = "",
  val companyName: String = "",
  val jobState: String = "Bihar",
  val jobDistrict: String = "Patna",
  val education: String = "",
  val customEducation: String = "",
  val collegeName: String = "",
  val eduState: String = "Bihar",
  val eduDistrict: String = "Patna",
  val jobNature: String = "Private",
  val state: String = "Bihar",
  val district: String = "",
  val villageTown: String = "",
  val location: String = "",
  val income: String = "",
  val height: String = "",
  val weightKg: String = "",
  val complexion: String = "Wheatish",
  val bloodGroup: String = "A+",
  val disability: String = "None",
  val motherTongue: String = "Hindi",
  val diet: String = "Occasionally Non-Veg",
  val maritalStatus: String = "Never Married",
  val bio: String = "",
  val fatherName: String = "",
  val fatherOccupation: String = "",
  val motherName: String = "",
  val motherOccupation: String = "",
  val marriedBrothers: String = "0",
  val unmarriedBrothers: String = "0",
  val marriedSisters: String = "0",
  val unmarriedSisters: String = "0",
  val familyDetails: String = "",
  val propertyDetails: String = "",
  val verified: Boolean = false,
  val isApproved: Boolean = false,
  val approvalStatus: String = "PENDING_APPROVAL",
  val photoPlaceholder: String = "",
  val createdAt: Long = System.currentTimeMillis()
) {
  fun toMatrimonyProfile(): MatrimonyProfile {
    val initials = name.split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("").uppercase()
    val fullCommunity = if (subCaste.isNotBlank()) "Tanti Samaj ($subCaste)" else community
    val locParts = listOfNotNull(villageTown.takeIf { it.isNotBlank() }, district.takeIf { it.isNotBlank() }, state.takeIf { it.isNotBlank() })
    val fullLocation = if (locParts.isNotEmpty()) locParts.joinToString(", ") else location.ifBlank { state }
    val effEdu = if (education == "Other Education" && customEducation.isNotBlank()) customEducation else education
    val fullProfession = if (jobNature.isNotBlank()) "$profession ($jobNature)" else profession
    val familySummary = listOfNotNull(
      fatherName.takeIf { it.isNotBlank() }?.let { "Father: $it (${fatherOccupation.ifBlank { "Homemaker" }})" },
      motherName.takeIf { it.isNotBlank() }?.let { "Mother: $it (${motherOccupation.ifBlank { "Homemaker" }})" },
      familyDetails.takeIf { it.isNotBlank() }
    ).joinToString(" • ")

    return MatrimonyProfile(
      id = id.ifBlank { "female_${System.currentTimeMillis()}" },
      name = name,
      age = age,
      dateOfBirth = dateOfBirth,
      gender = "Female",
      contactNumber = contactNumber,
      agentBrokerName = agentBrokerName,
      agentContactNumber = agentContactNumber,
      isAgentManaged = isAgentManaged,
      gotra = gotra,
      community = fullCommunity,
      subCaste = subCaste,
      profession = fullProfession,
      companyName = companyName,
      jobState = jobState,
      jobDistrict = jobDistrict,
      education = effEdu,
      customEducation = customEducation,
      collegeName = collegeName,
      eduState = eduState,
      eduDistrict = eduDistrict,
      jobNature = jobNature,
      state = state,
      district = district,
      villageTown = villageTown,
      location = fullLocation,
      income = income,
      height = height,
      weightKg = weightKg,
      complexion = complexion,
      bloodGroup = bloodGroup,
      disability = disability,
      motherTongue = motherTongue,
      diet = diet,
      maritalStatus = maritalStatus,
      bio = bio,
      fatherName = fatherName,
      fatherOccupation = fatherOccupation,
      motherName = motherName,
      motherOccupation = motherOccupation,
      marriedBrothers = marriedBrothers,
      unmarriedBrothers = unmarriedBrothers,
      marriedSisters = marriedSisters,
      unmarriedSisters = unmarriedSisters,
      familyDetails = familySummary.ifBlank { familyDetails },
      propertyDetails = propertyDetails,
      verified = verified,
      photoPlaceholder = photoPlaceholder.ifBlank { initials.ifBlank { "FU" } },
      kundaliMatchScore = 90
    )
  }

  fun toMap(): Map<String, Any> {
    val fullLocation = if (district.isNotBlank()) "$district, $state" else location.ifBlank { state }
    return mapOf(
      "id" to id,
      "name" to name,
      "age" to age,
      "dateOfBirth" to dateOfBirth,
      "gender" to "Female",
      "contactNumber" to contactNumber,
      "agentBrokerName" to agentBrokerName,
      "agentContactNumber" to agentContactNumber,
      "isAgentManaged" to isAgentManaged,
      "gotra" to gotra,
      "community" to community,
      "subCaste" to subCaste,
      "profession" to profession,
      "companyName" to companyName,
      "jobState" to jobState,
      "jobDistrict" to jobDistrict,
      "education" to education,
      "customEducation" to customEducation,
      "collegeName" to collegeName,
      "eduState" to eduState,
      "eduDistrict" to eduDistrict,
      "jobNature" to jobNature,
      "state" to state,
      "district" to district,
      "villageTown" to villageTown,
      "location" to fullLocation,
      "income" to income,
      "height" to height,
      "weightKg" to weightKg,
      "complexion" to complexion,
      "bloodGroup" to bloodGroup,
      "disability" to disability,
      "motherTongue" to motherTongue,
      "diet" to diet,
      "maritalStatus" to maritalStatus,
      "bio" to bio,
      "fatherName" to fatherName,
      "fatherOccupation" to fatherOccupation,
      "motherName" to motherName,
      "motherOccupation" to motherOccupation,
      "marriedBrothers" to marriedBrothers,
      "unmarriedBrothers" to unmarriedBrothers,
      "marriedSisters" to marriedSisters,
      "unmarriedSisters" to unmarriedSisters,
      "familyDetails" to familyDetails,
      "propertyDetails" to propertyDetails,
      "verified" to verified,
      "photoPlaceholder" to photoPlaceholder,
      "createdAt" to createdAt
    )
  }
}

data class AgentUser(
  val id: String = "",
  val agentName: String = "",
  val bureauName: String = "",
  val state: String = "Bihar",
  val location: String = "",
  val phone: String = "",
  val whatsapp: String = "",
  val experienceYears: Int = 0,
  val totalMatches: Int = 0,
  val successfulWeddings: String = "",
  val feesCharged: String = "",
  val verifiedB2B: Boolean = true,
  val isApproved: Boolean = false,
  val approvalStatus: String = "PENDING_APPROVAL",
  val specialization: String = "",
  val bio: String = "",
  val photoPlaceholder: String = "",
  val createdAt: Long = System.currentTimeMillis()
) {
  fun toAgentDetail(): AgentDetail {
    val fullLoc = if (location.contains(state, ignoreCase = true)) location else "$location, $state"
    return AgentDetail(
      id = id.ifBlank { "agent_${System.currentTimeMillis()}" },
      agentName = agentName,
      bureauName = bureauName,
      state = state,
      location = fullLoc,
      phone = phone,
      whatsapp = whatsapp,
      experienceYears = experienceYears,
      totalMatches = totalMatches,
      successfulWeddings = successfulWeddings.ifBlank { if (totalMatches > 0) "$totalMatches+" else "50+" },
      feesCharged = feesCharged.ifBlank { "Nominal Fee" },
      verifiedB2B = verifiedB2B,
      specialization = specialization,
      bio = bio,
      photoPlaceholder = photoPlaceholder
    )
  }

  fun toMap(): Map<String, Any> {
    val fullLoc = if (location.contains(state, ignoreCase = true)) location else "$location, $state"
    return mapOf(
      "id" to id,
      "agentName" to agentName,
      "bureauName" to bureauName,
      "state" to state,
      "location" to fullLoc,
      "phone" to phone,
      "whatsapp" to whatsapp,
      "experienceYears" to experienceYears,
      "totalMatches" to totalMatches,
      "successfulWeddings" to successfulWeddings,
      "feesCharged" to feesCharged,
      "verifiedB2B" to verifiedB2B,
      "isApproved" to isApproved,
      "approvalStatus" to approvalStatus,
      "specialization" to specialization,
      "bio" to bio,
      "photoPlaceholder" to photoPlaceholder,
      "createdAt" to createdAt
    )
  }
}

data class MatrimonyProfile(
  val id: String = "",
  val name: String = "",
  val age: Int = 0,
  val dateOfBirth: String = "",
  val gender: String = "", // "Male" or "Female"
  val contactNumber: String = "",
  val agentBrokerName: String = "",
  val agentContactNumber: String = "",
  val isAgentManaged: Boolean = false,
  val gotra: String = "",
  val community: String = "",
  val subCaste: String = "",
  val profession: String = "",
  val companyName: String = "",
  val jobState: String = "",
  val jobDistrict: String = "",
  val education: String = "",
  val customEducation: String = "",
  val collegeName: String = "",
  val eduState: String = "",
  val eduDistrict: String = "",
  val jobNature: String = "",
  val state: String = "",
  val district: String = "",
  val villageTown: String = "",
  val location: String = "",
  val income: String = "",
  val height: String = "",
  val weightKg: String = "",
  val complexion: String = "",
  val bloodGroup: String = "",
  val disability: String = "",
  val motherTongue: String = "",
  val diet: String = "",
  val maritalStatus: String = "",
  val bio: String = "",
  val fatherName: String = "",
  val fatherOccupation: String = "",
  val motherName: String = "",
  val motherOccupation: String = "",
  val marriedBrothers: String = "",
  val unmarriedBrothers: String = "",
  val marriedSisters: String = "",
  val unmarriedSisters: String = "",
  val familyDetails: String = "",
  val propertyDetails: String = "",
  val verified: Boolean = false,
  val approvalStatus: String = "APPROVED",
  val photoPlaceholder: String = "",
  var isShortlisted: Boolean = false,
  var interestSent: Boolean = false,
  var connectStatus: String = "ACCEPTED", // "NONE", "PENDING_SENT", "PENDING_RECEIVED", "ACCEPTED", "DECLINED"
  val kundaliMatchScore: Int = 85
) {
  val activeContactNumber: String
    get() = if (isAgentManaged && agentContactNumber.isNotBlank()) agentContactNumber else contactNumber
}

data class AgentDetail(
  val id: String = "",
  val agentName: String = "",
  val bureauName: String = "",
  val state: String = "Bihar",
  val location: String = "",
  val phone: String = "",
  val whatsapp: String = "",
  val experienceYears: Int = 0,
  val totalMatches: Int = 0,
  val successfulWeddings: String = "",
  val feesCharged: String = "",
  val verifiedB2B: Boolean = true,
  val specialization: String = "",
  val bio: String = "",
  val photoPlaceholder: String = ""
)

data class ChatMessage(
  val id: String = "",
  val senderId: String = "",
  val senderName: String = "",
  val receiverId: String = "",
  val receiverName: String = "",
  val profileId: String = "",
  val message: String = "",
  val timestamp: Long = 0L,
  val isFromMe: Boolean = false
)

data class InterestRequest(
  val id: String = "",
  val senderId: String = "",
  val senderName: String = "",
  val receiverId: String = "",
  val receiverName: String = "",
  val status: String = "PENDING", // "PENDING", "ACCEPTED", "DECLINED"
  val timestamp: Long = System.currentTimeMillis()
)

data class CommunityEvent(
  val id: String = "",
  val title: String = "",
  val agentName: String = "",
  val agentId: String = "",
  val startDate: String = "",
  val endDate: String = "",
  val state: String = "Bihar",
  val district: String = "Patna",
  val venueAddress: String = "",
  val location: String = "",
  val details: String = "",
  val timestamp: Long = System.currentTimeMillis()
)

data class UserApprovalRequest(
  val id: String = "",
  val userId: String = "",
  val userName: String = "",
  val userRole: String = "", // "MALE", "FEMALE", "AGENT"
  val contactNumber: String = "",
  val location: String = "",
  val gotra: String = "",
  val photoUrl: String = "",
  val isApproved: Boolean = false,
  val status: String = "PENDING_APPROVAL", // "PENDING_APPROVAL", "APPROVED", "REJECTED"
  val submittedAt: Long = System.currentTimeMillis()
)

data class VerificationRequest(
  val id: String = "",
  val fullName: String = "",
  val aadhaarNumber: String = "",
  val gotra: String = "",
  val status: String = "Verified",
  val aadhaarDocUrl: String = "",
  val submittedAt: Long = System.currentTimeMillis()
)
