package com.travel.config;

import com.travel.entity.Announcement;
import com.travel.mapper.AnnouncementMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(4)
@RequiredArgsConstructor
public class AnnouncementDataInitializer implements ApplicationRunner {

    private final AnnouncementMapper announcementMapper;

    @Override
    public void run(ApplicationArguments args) {
        if (announcementMapper.selectCount(null) > 0) return;

        Announcement a1 = new Announcement();
        a1.setTitle("网站服务器维护通知");
        a1.setContent("尊敬的用户：\n\n为提升服务质量，我们将于本周六凌晨2:00-6:00进行系统维护。维护期间网站可能短暂无法访问，请提前安排好您的行程。\n\n感谢您的理解与支持！");
        a1.setStatus("active");
        announcementMapper.insert(a1);

        Announcement a2 = new Announcement();
        a2.setTitle("春节假期营业安排");
        a2.setContent("春节假期（初一至初七）期间，客服团队将正常为您服务。祝您新春快乐，旅途愉快！");
        a2.setStatus("active");
        announcementMapper.insert(a2);
    }
}
