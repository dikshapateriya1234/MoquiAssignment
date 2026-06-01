import org.moqui.context.ExecutionContext

ExecutionContext ec = context.ec

// 1. Validate that required parameters are provided
if (!context.partyId) {
    ec.message.addError("partyId is required but was not provided.")
}
if (!context.firstName) {
    ec.message.addError("firstName is required but was not provided.")
}
if (!context.lastName) {
    ec.message.addError("lastName is required but was not provided.")
}

// Return if any validation errors occurred
if (ec.message.hasError()) {
    return
}

// 2. Verify that a Party record exists for the given partyId
def party = ec.entity.find("party.Party").condition("partyId", context.partyId).one()
if (!party) {
    ec.message.addError("Party with ID ${context.partyId} does not exist. Cannot create Person.")
    return
}

// 3. Prepare the Person record fields
Map personFields = [
    partyId: context.partyId,
    firstName: context.firstName,
    lastName: context.lastName
]

if (context.dateOfBirth) {
    if (context.dateOfBirth instanceof String) {
        personFields.dateOfBirth = ec.l10n.parseDate(context.dateOfBirth, null)
    } else {
        personFields.dateOfBirth = context.dateOfBirth
    }
}

// Accept and process any additional parameters that match Person fields
def personEntity = ec.entity.getEntityDefinition("party.Person")
for (String fieldName in personEntity.getFieldNames(true, true, false)) {
    if (!personFields.containsKey(fieldName) && context.get(fieldName) != null) {
        personFields.put(fieldName, context.get(fieldName))
    }
}

// 4. Create the Person record
ec.entity.makeValue("party.Person").setAll(personFields).create()

// 5. Return the response string
return [response: "Person ${context.firstName} ${context.lastName} created successfully!"]
