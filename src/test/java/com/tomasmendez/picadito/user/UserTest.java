package com.tomasmendez.picadito.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.tomasmendez.picadito.shared.exception.ConflictException;
import org.junit.jupiter.api.Test;

class UserTest {

    private User newOwner() {
        return new User("club@mail.com", "hash", "Club Owner", null, Role.OWNER);
    }

    @Test
    void ownerShouldStartPendingAndPlayerShouldHaveNoOwnerStatus() {
        User player = new User("ana@mail.com", "hash", "Ana Pérez", null, Role.PLAYER);

        assertThat(newOwner().getOwnerStatus()).isEqualTo(OwnerStatus.PENDING);
        assertThat(player.getOwnerStatus()).isNull();
    }

    @Test
    void pendingOwnerCanBeApproved() {
        User owner = newOwner();

        owner.approveOwner();

        assertThat(owner.getOwnerStatus()).isEqualTo(OwnerStatus.APPROVED);
        assertThat(owner.isApprovedOwner()).isTrue();
    }

    @Test
    void ownerThatIsNotPendingCannotBeApprovedOrRejected() {
        User owner = newOwner();
        owner.rejectOwner();

        assertThatThrownBy(owner::approveOwner).isInstanceOf(ConflictException.class);
        assertThat(owner.isApprovedOwner()).isFalse();
    }

    @Test
    void playerCannotBeApproved() {
        User player = new User("ana@mail.com", "hash", "Ana Pérez", null, Role.PLAYER);

        assertThatThrownBy(player::approveOwner).isInstanceOf(ConflictException.class);
    }
}
