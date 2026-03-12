package sample.web.controller;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import sample.common.dao.entity.Health;
import sample.common.dao.entity.UserData;
import sample.common.dao.entity.Users;
import sample.common.dao.repository.MealRepository;
import sample.common.dao.repository.TrainingRepository;
import sample.common.service.AuthService;
import sample.common.service.DashboardService;
import sample.common.service.HealthService;
import sample.common.service.MealService;
import sample.common.service.TrainingService;
import sample.common.service.UserDataService;

@Controller
public class WebPageController {
	private static final String SESSION_KEY_USER_UUID = "userUuid";

	private final AuthService authService;
	private final DashboardService dashboardService;
	private final MealService mealService;
	private final HealthService healthService;
	private final UserDataService userDataService;
	private final TrainingService trainingService;

	public WebPageController(AuthService authService,
			DashboardService dashboardService,
			MealService mealService,
			HealthService healthService,
			UserDataService userDataService,
			TrainingService trainingService) {
		this.authService = authService;
		this.dashboardService = dashboardService;
		this.mealService = mealService;
		this.healthService = healthService;
		this.userDataService = userDataService;
		this.trainingService = trainingService;
	}

	@GetMapping("/")
	public String root(HttpSession session) {
		return currentUserUuid(session).isPresent() ? "redirect:/top" : "redirect:/login";
	}

	@GetMapping("/login")
	public String loginPage(Model model) {
		if (!model.containsAttribute("form")) {
			model.addAttribute("form", new LoginForm("", ""));
		}
		return "login";
	}

	@PostMapping("/login")
	public String login(@ModelAttribute LoginForm form, HttpSession session, RedirectAttributes ra) {
		Optional<Users> user = authService.login(form.userName(), form.password());
		if (user.isEmpty()) {
			ra.addFlashAttribute("error", "ユーザー名またはパスワードが違います");
			ra.addFlashAttribute("form", form);
			return "redirect:/login";
		}
		session.setAttribute(SESSION_KEY_USER_UUID, user.get().getUuid().toString());
		return "redirect:/top";
	}

	@GetMapping("/signup")
	public String signupPage(Model model) {
		if (!model.containsAttribute("form")) {
			model.addAttribute("form", new SignupForm("", ""));
		}
		return "signup";
	}

	@PostMapping("/signup")
	public String signup(@ModelAttribute SignupForm form, HttpSession session, RedirectAttributes ra) {
		if (form.userName() == null || form.userName().isBlank() || form.password() == null || form.password().isBlank()) {
			ra.addFlashAttribute("error", "ユーザー名とパスワードは必須です");
			ra.addFlashAttribute("form", form);
			return "redirect:/signup";
		}
		try {
			UUID userUuid = authService.signup(form.userName(), form.password());
			session.setAttribute(SESSION_KEY_USER_UUID, userUuid.toString());
			return "redirect:/top";
		} catch (IllegalArgumentException ex) {
			ra.addFlashAttribute("error", ex.getMessage());
			ra.addFlashAttribute("form", form);
			return "redirect:/signup";
		}
	}

	@PostMapping("/logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/login";
	}

	@GetMapping("/top")
	public String top(HttpSession session, Model model) {
		UUID userUuid = requireUserUuid(session);
		DashboardService.DashboardView dashboard = dashboardService.build(userUuid);
		model.addAttribute("dashboard", dashboard);
		model.addAttribute("today", LocalDate.now());
		model.addAttribute("topActual", Map.of(
				"protein", dashboard.totals().protein(),
				"fat", dashboard.totals().fat(),
				"carbohydrate", dashboard.totals().carbohydrate()));
		model.addAttribute("topGoal", Map.of(
				"protein", dashboard.goals().getProteinG(),
				"fat", dashboard.goals().getFatG(),
				"carbohydrate", dashboard.goals().getCarbohydrateG()));
		return "top";
	}

	@GetMapping("/meal/new")
	public String mealPage(HttpSession session, Model model) {
		requireUserUuid(session);
		if (!model.containsAttribute("form")) {
			model.addAttribute("form", new MealForm(0, 0, 0, 0, "朝"));
		}
		return "meal-form";
	}

	@PostMapping("/meal/new")
	public String addMeal(@ModelAttribute MealForm form, HttpSession session, RedirectAttributes ra) {
		UUID userUuid = requireUserUuid(session);
		mealService.addTodayMeal(userUuid, form.protein(), form.fat(), form.carbohydrate(), form.cal(), form.timing());
		ra.addFlashAttribute("message", "食事実績を登録しました");
		return "redirect:/meal/new";
	}

	@GetMapping("/health/new")
	public String healthInputPage(HttpSession session, Model model) {
		UUID userUuid = requireUserUuid(session);
		Health today = healthService.getToday(userUuid).orElse(null);
		if (!model.containsAttribute("form")) {
			double weight = today == null || today.getWeight() == null ? 0.0 : today.getWeight();
			double fat = today == null || today.getFatPercentage() == null ? 0.0 : today.getFatPercentage();
			model.addAttribute("form", new HealthForm(weight, fat));
		}
		model.addAttribute("today", today);
		return "health-form";
	}

	@PostMapping("/health/new")
	public String saveHealth(@ModelAttribute HealthForm form, HttpSession session, RedirectAttributes ra) {
		UUID userUuid = requireUserUuid(session);
		healthService.upsertToday(userUuid, form.weight(), form.fatPercentage());
		ra.addFlashAttribute("message", "体重・体脂肪率を更新しました");
		return "redirect:/health/new";
	}

	@GetMapping("/health/graph")
	public String healthGraph(HttpSession session,
			@RequestParam(required = false) LocalDate from,
			@RequestParam(required = false) LocalDate to,
			Model model) {
		UUID userUuid = requireUserUuid(session);
		LocalDate end = to == null ? LocalDate.now() : to;
		LocalDate start = from == null ? end.minusDays(29) : from;
		List<Health> rows = healthService.getRange(userUuid, start, end);
		UserData userData = userDataService.getUserData(userUuid);
		model.addAttribute("rows", rows);
		model.addAttribute("chartRows", rows.stream().map(r -> {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("date", r.getDate() == null ? null : r.getDate().toString());
			m.put("weight", r.getWeight());
			m.put("fatPercentage", r.getFatPercentage());
			return m;
		}).toList());
		model.addAttribute("from", start);
		model.addAttribute("to", end);
		model.addAttribute("targetWeight", userData.getTargetWeight());
		model.addAttribute("targetFat", userData.getTargetFatPercentage());
		return "health-graph";
	}

	@GetMapping("/pfc/history")
	public String pfcHistory(HttpSession session,
			@RequestParam(defaultValue = "0") int weekOffset,
			Model model) {
		UUID userUuid = requireUserUuid(session);
		List<MealRepository.DailyTotals> rows = mealService.getWeekHistory(userUuid, weekOffset);
		LocalDate start = LocalDate.now().with(DayOfWeek.MONDAY).plusWeeks(weekOffset);
		model.addAttribute("rows", rows);
		model.addAttribute("chartRows", rows.stream().map(r -> {
			Map<String, Object> m = new LinkedHashMap<>();
			m.put("date", r.date().toString());
			m.put("protein", r.protein());
			m.put("fat", r.fat());
			m.put("carbohydrate", r.carbohydrate());
			m.put("cal", r.cal());
			return m;
		}).toList());
		model.addAttribute("weekOffset", weekOffset);
		model.addAttribute("weekStart", start);
		model.addAttribute("weekEnd", start.plusDays(6));
		return "pfc-history";
	}

	@GetMapping("/pfc/history/export")
	public ResponseEntity<byte[]> exportPfcHistoryCsv(HttpSession session,
			@RequestParam(defaultValue = "0") int weekOffset) {
		UUID userUuid = requireUserUuid(session);
		LocalDate start = LocalDate.now().with(DayOfWeek.MONDAY).plusWeeks(weekOffset);
		List<MealRepository.DailyTotals> rows = mealService.getWeekHistory(userUuid, weekOffset);
		String filename = "pfc-history-" + start + ".csv";
		byte[] csv = buildPfcHistoryCsv(rows).getBytes(StandardCharsets.UTF_8);

		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
				.contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
				.body(csv);
	}

	@GetMapping("/settings")
	public String settingsPage(HttpSession session, Model model) {
		UUID userUuid = requireUserUuid(session);
		UserData data = userDataService.getUserData(userUuid);
		Users user = authService.findByUuid(userUuid).orElseThrow();
		if (!model.containsAttribute("form")) {
			model.addAttribute("form", new SettingForm(
					user.getUserName(),
					"",
					data.getProteinG(),
					data.getFatG(),
					data.getCarbohydrateG(),
					data.getCalG(),
					user.getHeight() == null ? 170 : user.getHeight(),
					data.getTargetWeight(),
					data.getTargetFatPercentage()));
		}
		return "settings";
	}

	@PostMapping("/settings")
	public String saveSettings(@ModelAttribute SettingForm form, HttpSession session, RedirectAttributes ra) {
		UUID userUuid = requireUserUuid(session);
		userDataService.updateSettings(userUuid,
				form.userName(),
				form.password(),
				form.proteinG(),
				form.fatG(),
				form.carbohydrateG(),
				form.calG(),
				form.height(),
				form.targetWeight(),
				form.targetFatPercentage());
		ra.addFlashAttribute("message", "設定を更新しました");
		return "redirect:/settings";
	}

	@GetMapping("/training")
	public String trainingPage(HttpSession session, Model model) {
		UUID userUuid = requireUserUuid(session);
		List<TrainingRepository.MenuItem> menus = trainingService.getMenus(userUuid);
		List<TrainingRepository.TodoItem> todo = trainingService.getTodayTodo(userUuid);
		List<TrainingRepository.LogItem> logs = trainingService.getHistory(userUuid, LocalDate.now().minusDays(6), LocalDate.now());
		model.addAttribute("menus", menus);
		model.addAttribute("todoRows", todo);
		model.addAttribute("logRows", logs);
		model.addAttribute("today", LocalDate.now());
		model.addAttribute("todoForm", new TodoForm(LocalDate.now(), 0, null, null));
		model.addAttribute("logForm", new LogForm(LocalDate.now(), 0, 3, 10, null, ""));
		model.addAttribute("menuForm", new MenuForm(""));
		return "training";
	}

	@PostMapping("/training/menu")
	public String addMenu(@ModelAttribute MenuForm form, HttpSession session, RedirectAttributes ra) {
		UUID userUuid = requireUserUuid(session);
		if (form.name() != null && !form.name().isBlank()) {
			trainingService.addMenu(userUuid, form.name());
		}
		ra.addFlashAttribute("message", "メニューを追加しました");
		return "redirect:/training";
	}

	@PostMapping("/training/todo")
	public String addTodo(@ModelAttribute TodoForm form, HttpSession session, RedirectAttributes ra) {
		UUID userUuid = requireUserUuid(session);
		LocalDate date = form.date() == null ? LocalDate.now() : form.date();
		trainingService.addTodo(userUuid, date, form.menuId(), form.plannedSets(), form.plannedReps());
		ra.addFlashAttribute("message", "TODOを追加しました");
		return "redirect:/training";
	}

	@PostMapping("/training/todo/done")
	public String doneTodo(@RequestParam int todoId, HttpSession session, RedirectAttributes ra) {
		UUID userUuid = requireUserUuid(session);
		trainingService.markDone(userUuid, todoId);
		ra.addFlashAttribute("message", "TODOを完了にしました");
		return "redirect:/training";
	}

	@PostMapping("/training/log")
	public String addLog(@ModelAttribute LogForm form, HttpSession session, RedirectAttributes ra) {
		UUID userUuid = requireUserUuid(session);
		LocalDate date = form.date() == null ? LocalDate.now() : form.date();
		trainingService.addLog(userUuid,
				date,
				form.menuId(),
				form.sets(),
				form.reps(),
				form.weightKg(),
				form.memo());
		ra.addFlashAttribute("message", "トレーニング履歴を登録しました");
		return "redirect:/training";
	}

	@GetMapping("/training/history")
	public String trainingHistory(HttpSession session,
			@RequestParam(required = false) LocalDate from,
			@RequestParam(required = false) LocalDate to,
			Model model) {
		UUID userUuid = requireUserUuid(session);
		LocalDate end = to == null ? LocalDate.now() : to;
		LocalDate start = from == null ? end.minusDays(29) : from;
		List<TrainingRepository.LogItem> logs = trainingService.getHistory(userUuid, start, end);
		model.addAttribute("rows", logs);
		model.addAttribute("from", start);
		model.addAttribute("to", end);
		return "training-history";
	}

	@ModelAttribute("flash")
	public Map<String, Object> flash(Model model) {
		return Map.of();
	}

	private String buildPfcHistoryCsv(List<MealRepository.DailyTotals> rows) {
		StringBuilder csv = new StringBuilder();
		csv.append("date,protein,fat,carbohydrate,cal\n");
		for (MealRepository.DailyTotals row : rows) {
			csv.append(row.date())
					.append(',')
					.append(row.protein())
					.append(',')
					.append(row.fat())
					.append(',')
					.append(row.carbohydrate())
					.append(',')
					.append(row.cal())
					.append('\n');
		}
		return csv.toString();
	}

	private UUID requireUserUuid(HttpSession session) {
		return currentUserUuid(session).orElseThrow(() -> new IllegalStateException("Login required"));
	}

	private Optional<UUID> currentUserUuid(HttpSession session) {
		Object raw = session.getAttribute(SESSION_KEY_USER_UUID);
		if (raw == null) {
			return Optional.empty();
		}
		return Optional.of(UUID.fromString(raw.toString()));
	}

	public record LoginForm(String userName, String password) {
	}

	public record SignupForm(String userName, String password) {
	}

	public record MealForm(int protein, int fat, int carbohydrate, int cal, String timing) {
	}

	public record HealthForm(double weight, double fatPercentage) {
	}

	public record SettingForm(String userName,
			String password,
			int proteinG,
			int fatG,
			int carbohydrateG,
			int calG,
			int height,
			Double targetWeight,
			Double targetFatPercentage) {
	}

	public record MenuForm(String name) {
	}

	public record TodoForm(LocalDate date, int menuId, Integer plannedSets, Integer plannedReps) {
	}

	public record LogForm(LocalDate date, int menuId, int sets, int reps, Integer weightKg, String memo) {
	}
}
