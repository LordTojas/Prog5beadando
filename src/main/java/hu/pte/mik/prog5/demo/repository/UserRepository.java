package hu.pte.mik.prog5.demo.repository;

import hu.pte.mik.prog5.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository  extends JpaRepository<User, Long> {

    User findByUsername(String username);
}
