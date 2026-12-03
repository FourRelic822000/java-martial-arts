package assignment.service;

import assignment.model.FacilityProblem;
import assignment.util.FileUtil;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProblemService {

    public List<FacilityProblem> getAll() {
        return FileUtil.readProblems();
    }

    public List<FacilityProblem> search(String keyword, String statusFilter) {
        List<FacilityProblem> result = new ArrayList<>();
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();

        for (FacilityProblem p : getAll()) {
            boolean keywordMatch = kw.isEmpty()
                    || p.getProblemId().toLowerCase().contains(kw)
                    || p.getProblemType().toLowerCase().contains(kw)
                    || p.getDescription().toLowerCase().contains(kw);

            boolean statusMatch = statusFilter == null
                    || "All".equalsIgnoreCase(statusFilter)
                    || p.getStatus().equalsIgnoreCase(statusFilter);

            if (keywordMatch && statusMatch) result.add(p);
        }
        return result;
    }

    public boolean updateStatus(String problemId, String newStatus,
                                String handledBy, String note) {
        List<FacilityProblem> list = getAll();

        for (FacilityProblem p : list) {
            if (p.getProblemId().equalsIgnoreCase(problemId)) {
                if (!p.canTransitionTo(newStatus)) return false;

                p.setStatus(newStatus);
                p.setHandledBy(handledBy);
                p.setResolutionNote(note);

                if ("Resolved".equals(newStatus)) {
                    p.setResolvedDate(LocalDate.now().toString());
                }

                FileUtil.writeProblems(list);
                return true;
            }
        }
        return false;
    }
}