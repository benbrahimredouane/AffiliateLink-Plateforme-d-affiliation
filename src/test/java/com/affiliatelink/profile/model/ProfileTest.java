package com.affiliatelink.profile.model;

import com.affiliatelink.common.exception.StatusInvalidException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

class ProfileTest {

    @ParameterizedTest
    @CsvSource({
            "PENDING,ACTIVE",
            "ACTIVE,SUSPENDED",
            "SUSPENDED,ACTIVE"
    })
    void shouldChangeStatusOnlyAllowed( Status current , Status newStatus) {
        //arrange
        TestProfile profile = createProfile(current);

        //act
        profile.changeStatus(newStatus);

        //assert

        assertThat(profile.getStatus()).isEqualTo(newStatus);
        assertEquals(newStatus , profile.getStatus());


    }

    @ParameterizedTest
    @CsvSource({
            "PENDING,PENDING",
            "PENDING,SUSPENDED",
            "ACTIVE,ACTIVE",
            "ACTIVE,PENDING",
            "SUSPENDED,SUSPENDED",
            "SUSPENDED,PENDING"
    })
    void shouldRejectInvalidStatusTransitions(
            Status current,
            Status newStatus
    ) {
        TestProfile profile = createProfile(current);

        assertThatThrownBy(() -> profile.changeStatus(newStatus))
                .isInstanceOf(StatusInvalidException.class)
                .hasMessage(
                        "cannot change from: " + current + " to : " + newStatus
                );

        assertThat(profile.getStatus()).isEqualTo(current);
    }

    private TestProfile createProfile(Status st){
        TestProfile profile = new TestProfile();
        if(st == Status.ACTIVE){
            profile.changeStatus(Status.ACTIVE);

        }
        if(st == Status.SUSPENDED){
            profile.changeStatus(Status.ACTIVE);
            profile.changeStatus(Status.SUSPENDED);
        }
        return profile;
    }
    private static class TestProfile extends Profile{

    }
}