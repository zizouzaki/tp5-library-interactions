
package library.service;

import library.model.Member;
import java.util.HashMap;
import java.util.Map;

public class MemberRegistry {

    private Map<String, Member> members = new HashMap<>();

    public void register(Member member) {
        members.put(member.getMemberNumber(), member);
    }

    public Member find(String memberNumber) {
        Member member = members.get(memberNumber);

        if (member == null) {
            throw new IllegalArgumentException("Member not found");
        }

        return member;
    }
}
