package com.example.backend.region.domain;


import com.example.backend.global.exception.GlobalException;
import com.example.backend.global.exception.errorcode.CharacterExceptionCode;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CharacterRepository extends JpaRepository<Character, Long> {

    default Character getByCharacterId(int characterId) {
        return findByCharacterId(characterId).orElseThrow(
                () -> new GlobalException(CharacterExceptionCode.CHARACTER_NOT_FOUND));
    }

    Optional<Character> findByCharacterId(int characterId);

    default Character getByIsDefaultTrue() {
        return findByIsDefaultTrue().orElseThrow(
                () -> new GlobalException(CharacterExceptionCode.CHARACTER_NOT_FOUND));
    }

    Optional<Character> findByIsDefaultTrue();
}
