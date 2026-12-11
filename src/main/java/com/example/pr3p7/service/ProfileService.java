package com.example.pr3p7.service;

import com.example.pr3p7.model.ProfileModel;
import com.example.pr3p7.repository.ProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProfileService {

    @Autowired
    private ProfileRepository profileRepository;

    public List<ProfileModel> findAll() {
        return profileRepository.findAll();
    }

    // ✅ Возвращаем ProfileModel (или null), а не Optional
    public ProfileModel findById(Long id) {
        return profileRepository.findById(id).orElse(null);
    }

    public ProfileModel findByUserId(Long userId) {
        return profileRepository.findByUserId(userId).orElse(null);
    }

    public ProfileModel save(ProfileModel profile) {
        return profileRepository.save(profile);
    }

    // ✅ Добавляем метод delete (для контроллера)
    public void delete(Long id) {
        profileRepository.deleteById(id);
    }

    // Оставляем deleteById как алиас (если где-то используется)
    public void deleteById(Long id) {
        profileRepository.deleteById(id);
    }

    public void deleteByUserId(Long userId) {
        profileRepository.deleteByUserId(userId);
    }

    public boolean existsByUserId(Long userId) {
        return profileRepository.existsByUserId(userId);
    }
}