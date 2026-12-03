package assignment.service;

import assignment.model.Equipment;
import assignment.util.FileUtil;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EquipmentService {

    public List<Equipment> getAll() {
        return FileUtil.readEquipment();
    }

    public Equipment findById(String id) {
        for (Equipment e : getAll()) {
            if (e.getEquipmentId().equalsIgnoreCase(id)) return e;
        }
        return null;
    }

    public List<Equipment> search(String keyword, String field) {
        List<Equipment> result = new ArrayList<>();
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();

        for (Equipment e : getAll()) {
            boolean match;
            if ("ID".equalsIgnoreCase(field)) {
                match = e.getEquipmentId().toLowerCase().contains(kw);
            } else {
                match = e.getName().toLowerCase().contains(kw);
            }
            if (match) result.add(e);
        }
        return result;
    }

    public String generateNextId() {
        int max = 0;
        for (Equipment e : getAll()) {
            String id = e.getEquipmentId();
            if (id.startsWith("EQ")) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(2)));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return String.format("EQ%03d", max + 1);
    }

    public boolean add(Equipment e) {
        if (findById(e.getEquipmentId()) != null) return false;
        if (e.getQuantity() < 0 || e.getUnitPrice() < 0) return false;

        List<Equipment> list = getAll();
        e.setLastUpdated(LocalDate.now().toString());
        list.add(e);
        FileUtil.writeEquipment(list);
        return true;
    }

    public boolean update(Equipment updated) {
        List<Equipment> list = getAll();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getEquipmentId().equalsIgnoreCase(updated.getEquipmentId())) {
                updated.setLastUpdated(LocalDate.now().toString());
                list.set(i, updated);
                FileUtil.writeEquipment(list);
                return true;
            }
        }
        return false;
    }

    public boolean delete(String id) {
        List<Equipment> list = getAll();
        boolean removed = list.removeIf(e -> e.getEquipmentId().equalsIgnoreCase(id));
        if (removed) FileUtil.writeEquipment(list);
        return removed;
    }
}