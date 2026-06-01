import org.moqui.context.ExecutionContext

ExecutionContext ec = context.ec

// Get parameters from context
String partyId = context.partyId
String partyTypeEnumId = context.partyTypeEnumId ?: 'PERSON'

// Auto-generate partyId if not provided
if (!partyId) {
    partyId = ec.entity.sequencedIdPrimary('com.party.Party', null, null)
}

// Create the Party record
ec.service.sync().name('create#com.party.Party')
    .parameters([partyId: partyId, partyTypeEnumId: partyTypeEnumId, createDate: ec.user.nowTimestamp])
    .call()

context.partyId = partyId
context.result = "Party created successfully with ID: ${partyId}"
