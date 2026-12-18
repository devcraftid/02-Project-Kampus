<?php
session_start();

if (isset($_SESSION['mahasiswa_id'])) {
    header('Location: dashboard.php');
    exit;
}

header('Location: login.php');
exit;
