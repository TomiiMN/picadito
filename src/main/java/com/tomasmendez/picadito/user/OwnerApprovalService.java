package com.tomasmendez.picadito.user;

import java.util.List;

import com.tomasmendez.picadito.shared.exception.ResourceNotFoundException;
import com.tomasmendez.picadito.user.dto.UserResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OwnerApprovalService {

    private static final Logger log = LoggerFactory.getLogger(OwnerApprovalService.class);

    private final UserRepository userRepository;

    public OwnerApprovalService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findPendingOwners() {
        return userRepository
                .findByRoleAndOwnerStatusOrderByCreatedAtAsc(Role.OWNER, OwnerStatus.PENDING)
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse approve(Long ownerId) {
        User owner = findUser(ownerId);
        owner.approveOwner();
        log.info("Owner {} approved", ownerId);
        return UserResponse.from(owner);
    }

    @Transactional
    public UserResponse reject(Long ownerId) {
        User owner = findUser(ownerId);
        owner.rejectOwner();
        log.info("Owner {} rejected", ownerId);
        return UserResponse.from(owner);
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
}
