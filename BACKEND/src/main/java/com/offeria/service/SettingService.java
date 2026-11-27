package com.offeria.service;

import com.offeria.entity.PlatformSetting;
import com.offeria.repository.PlatformSettingRepository;
import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;

/** Paramètres modifiables par l'administrateur (module 36), avec valeurs par défaut sûres. */
@Service
public class SettingService {
    private final PlatformSettingRepository repo;
    private final ConcurrentHashMap<String, String> cache = new ConcurrentHashMap<>();

    public SettingService(PlatformSettingRepository repo) { this.repo = repo; }

    public String get(String key, String def) {
        String v = cache.get(key);
        if (v == null) {
            v = repo.findBySettingKey(key).map(PlatformSetting::getSettingValue).orElse(null);
            if (v != null) cache.put(key, v);
        }
        return v == null ? def : v;
    }

    public int getInt(String key, int def) {
        try { return Integer.parseInt(get(key, String.valueOf(def)).trim()); } catch (NumberFormatException e) { return def; }
    }

    public boolean getBool(String key, boolean def) { return Boolean.parseBoolean(get(key, String.valueOf(def))); }

    public void set(String key, String value, String description) {
        PlatformSetting s = repo.findBySettingKey(key).orElseGet(PlatformSetting::new);
        s.setSettingKey(key);
        s.setSettingValue(value);
        if (s.getDescription() == null) s.setDescription(description);
        repo.save(s);
        cache.put(key, value);
    }

    public void evict() { cache.clear(); }
}
