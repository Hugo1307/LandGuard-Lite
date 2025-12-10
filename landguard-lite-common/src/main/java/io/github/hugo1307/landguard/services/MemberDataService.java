package io.github.hugo1307.landguard.services;

import com.google.inject.Inject;
import io.github.hugo1307.landguard.data.domain.Member;
import io.github.hugo1307.landguard.repositories.MemberRepository;

import java.util.concurrent.CompletableFuture;

public class MemberDataService implements DataService {

    private final MemberRepository memberRepository;

    @Inject
    public MemberDataService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    /**
     * Update a member in the database.
     *
     * @param member the member to update
     * @return a {@link CompletableFuture} that resolves when the member is updated
     */
    public CompletableFuture<Void> updateMember(Member member) {
        return memberRepository.update(member.toDataModel());
    }

    /**
     * Delete a member from the database.
     *
     * @param member the member to delete
     * @return a {@link CompletableFuture} that resolves when the member is deleted
     */
    public CompletableFuture<Void> deleteMember(Member member) {
        return memberRepository.delete(member.toDataModel());
    }

}
