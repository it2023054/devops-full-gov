package gr.hua.dit.mycitygov.core.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Set;

import org.junit.jupiter.api.Test;

import gr.hua.dit.mycitygov.core.service.model.Person;
import gr.hua.dit.mycitygov.core.service.model.PersonType;
import gr.hua.dit.mycitygov.nocgov.dto.PersonResponse;

class PersonUtilsTest {

    @Test
    void maskPhoneKeepsFirstThreeAndLastTwoDigits() {
        assertEquals("691*****78", PersonUtils.maskPhone("6912345678"));
    }

    @Test
    void maskPhoneReturnsShortValuesUnchanged() {
        assertEquals("1234", PersonUtils.maskPhone("1234"));
    }

    @Test
    void maskPhoneHandlesNull() {
        assertNull(PersonUtils.maskPhone(null));
    }

    @Test
    void personResponseIsMappedToPerson() {
        PersonResponse response = new PersonResponse(
                "123456789", "01019012345", "Maria", "Papadopoulou", "6912345678",
                PersonType.CITIZEN, Set.of());

        Person person = PersonUtils.personResponseToPerson(response);

        assertEquals("123456789", person.getAfm());
        assertEquals("01019012345", person.getAmka());
        assertEquals("Maria", person.getFirstName());
        assertEquals("Papadopoulou", person.getLastName());
        assertEquals("6912345678", person.getPhone());
        assertEquals(PersonType.CITIZEN, person.getType());
    }
}
