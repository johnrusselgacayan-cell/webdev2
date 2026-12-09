
package com.acel.webdev2.repository.toolshare;

import com.acel.webdev2.model.toolshare.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Integer> {
}
