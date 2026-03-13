package com.example.backend.region.domain;


import com.example.backend.global.exception.GlobalException;
import com.example.backend.global.exception.errorcode.AccountExceptionCode;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CharacterRepository extends JpaRepository<Character, Long> {

    default Character getByCharacterId(int characterId) {
        return findByCharacterId(characterId).orElseThrow(
                () -> new GlobalException(AccountExceptionCode.ACCOUNT_NOT_FOUND));
    }

    Optional<Character> findByCharacterId(int characterId);
}
