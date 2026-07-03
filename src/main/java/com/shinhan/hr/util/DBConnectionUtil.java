package com.shinhan.hr.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 설명 : DB 연결(Connection)을 만들어 주는 유틸리티 클래스.
 *        - JDBC 의 가장 기본 동작(드라이버 로드 → DriverManager.getConnection)을 담당한다.
 *        - 접속 정보는 소스에 하드코딩하지 않고 classpath 의 db.properties 에서 읽는다.
 *
 * [JDBC 프로그래밍의 5단계 흐름 — 꼭 기억할 것]
 *   1) 드라이버 로드      : Class.forName("oracle.jdbc.OracleDriver")
 *   2) 연결(Connection)   : DriverManager.getConnection(url, user, pw)   ← 이 클래스의 역할
 *   3) 명령(Statement)    : con.prepareStatement(sql)                    ← DAO 의 역할
 *   4) 실행/결과(ResultSet): pstmt.executeQuery() / executeUpdate()       ← DAO 의 역할
 *   5) 자원 반납(close)   : ResultSet → Statement → Connection 역순으로 닫기
 *
 * @author yslee
 * @since 2026-06-24
 * @version 1.2
 */
public class DBConnectionUtil {

	// db.properties 에서 읽어온 접속 정보를 담아둘 상수들.
	// static 으로 한 번만 읽어두고 재사용한다(매번 파일을 읽지 않도록).
	private static final String DRIVER;
	private static final String URL;
	private static final String USER;
	private static final String PASSWORD;

	/**
	 * static 초기화 블록 : 이 클래스가 처음 사용될 때 "딱 한 번" 실행된다.
	 * 여기서 db.properties 를 읽고, JDBC 드라이버를 메모리에 로드한다.
	 */
	static {
		// try-with-resources : InputStream 을 자동으로 close 해 준다.
		try (InputStream in = DBConnectionUtil.class
				.getClassLoader()
				.getResourceAsStream("db.properties")) {

			if (in == null) {
				// classpath 에서 db.properties 를 못 찾은 경우 -> 설정 누락
				throw new IllegalStateException(
						"db.properties 파일을 classpath 에서 찾을 수 없습니다. (src/main/java 위치 확인)");
			}

			Properties props = new Properties();
			props.load(in); // key=value 형태를 읽어 Properties 객체에 채운다.

			DRIVER = props.getProperty("db.driver");
			URL = props.getProperty("db.url");
			USER = props.getProperty("db.user");
			PASSWORD = props.getProperty("db.password");

			// 1) 드라이버 로드 : 드라이버 클래스를 메모리에 올리면 DriverManager 에 자동 등록된다.
			Class.forName(DRIVER);

		} catch (IOException e) {
			// 설정 파일 읽기 실패는 복구 불가능 -> 프로그램 기동 단계에서 바로 알린다.
			throw new ExceptionInInitializerError("db.properties 로딩 실패: " + e.getMessage());
		} catch (ClassNotFoundException e) {
			// JDBC 드라이버 jar(ojdbc6_g.jar)가 classpath 에 없을 때 발생.
			throw new ExceptionInInitializerError("JDBC 드라이버를 찾을 수 없습니다(ojdbc 확인): " + e.getMessage());
		}
	}

	// 인스턴스를 만들 필요가 없는 유틸 클래스이므로 생성자를 private 으로 막는다.
	private DBConnectionUtil() {
	}

	/**
	 * 새로운 DB Connection 을 반환한다.
	 * - 사용한 쪽(DAO/Service)에서 반드시 close() 해야 한다(try-with-resources 권장).
	 *
	 * @return 오라클 HR 계정에 연결된 Connection
	 * @throws SQLException 연결 실패 시(서버 다운, 비밀번호 오류, 리스너 미기동 등)
	 */
	public static Connection getConnection() throws SQLException {
		// 2) 연결 : 매 호출마다 새로운 물리적 연결을 만든다.
		//    (실무에서는 비용이 큰 연결을 매번 만들지 않도록 '커넥션 풀'을 쓴다 -> 후속 학습 과제)
		return DriverManager.getConnection(URL, USER, PASSWORD);
	}
}
