package com.shahzeb.gym.app;

import java.awt.EventQueue;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;

import com.shahzeb.gym.controller.BookingController;
import com.shahzeb.gym.transaction.jpa.JpaTransactionManager;
import com.shahzeb.gym.view.swing.GymSwingView;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(mixinStandardHelpOptions = true)
public class GymSwingApp implements Callable<Void> {

	@Option(names = { "--mysql-host" }, description = "MySQL host address")
	private String mysqlHost = "localhost";

	@Option(names = { "--mysql-port" }, description = "MySQL host port")
	private int mysqlPort = 3306;

	@Option(names = { "--db-name" }, description = "Database name")
	private String databaseName = "gym";

	@Option(names = { "--db-user" }, description = "Database user")
	private String databaseUser = "gym";

	@Option(names = { "--db-password" }, description = "Database password", required = true)
	private String databasePassword;

	public static void main(String[] args) {
		new CommandLine(new GymSwingApp()).execute(args);
	}

	@Override
	public Void call() {
		EventQueue.invokeLater(() -> {
			Map<String, String> properties = new HashMap<>();
			properties.put("jakarta.persistence.jdbc.url",
					"jdbc:mysql://" + mysqlHost + ":" + mysqlPort + "/" + databaseName);
			properties.put("jakarta.persistence.jdbc.user", databaseUser);
			properties.put("jakarta.persistence.jdbc.password", databasePassword);
			properties.put("hibernate.hbm2ddl.auto", "update");
			EntityManagerFactory entityManagerFactory = Persistence.createEntityManagerFactory("gym", properties);
			GymSwingView gymSwingView = new GymSwingView();
			BookingController bookingController = new BookingController(gymSwingView,
					new JpaTransactionManager(entityManagerFactory));
			gymSwingView.setBookingController(bookingController);
			gymSwingView.setVisible(true);
			bookingController.allFitnessClasses();
			bookingController.allMembers();
		});
		return null;
	}
}