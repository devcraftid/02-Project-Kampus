<?php
session_start();
require_once 'koneksi.php';

$success = '';
$error = '';
$nama = '';
$alamat = '';
$no_hp = '';
$tgl_lahir = '';
$email = '';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $nama      = trim($_POST['nama'] ?? '');
    $alamat    = trim($_POST['alamat'] ?? '');
    $no_hp     = trim($_POST['no_hp'] ?? '');
    $tgl_lahir = trim($_POST['tgl_lahir'] ?? '');
    $email     = trim($_POST['email'] ?? '');

    if ($nama === '' || $alamat === '' || $no_hp === '' || $tgl_lahir === '' || $email === '') {
        $error = 'Semua field wajib diisi.';
    } elseif (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
        $error = 'Format email tidak valid.';
    } else {
        $cekStmt = mysqli_prepare($conn, 'SELECT id FROM mahasiswa WHERE LOWER(email) = LOWER(?) LIMIT 1');
        mysqli_stmt_bind_param($cekStmt, 's', $email);
        mysqli_stmt_execute($cekStmt);
        mysqli_stmt_store_result($cekStmt);
        $sudahAda = mysqli_stmt_num_rows($cekStmt) > 0;
        mysqli_stmt_close($cekStmt);

        if ($sudahAda) {
            $error = 'Email sudah terdaftar.';
        } else {
            $stmt = mysqli_prepare(
                $conn,
                'INSERT INTO mahasiswa (nama, alamat, no_hp, tgl_lahir, email) VALUES (?, ?, ?, ?, ?)'
            );
            mysqli_stmt_bind_param($stmt, 'sssss', $nama, $alamat, $no_hp, $tgl_lahir, $email);

            if (mysqli_stmt_execute($stmt)) {
                $success = 'Data berhasil disimpan.';
                $nama = '';
                $alamat = '';
                $no_hp = '';
                $tgl_lahir = '';
                $email = '';
            } else {
                $error = 'Gagal menyimpan data: ' . mysqli_error($conn);
            }
            mysqli_stmt_close($stmt);
        }
    }
}
?>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Form Pendaftaran Mahasiswa UNPAM</title>
    <link rel="stylesheet" href="style.css">
</head>
<body>
    <div class="container container-md">
        <h2>Form Pendaftaran Mahasiswa UNPAM</h2>

        <?php if ($error !== ''): ?>
            <div class="alert alert-error"><?= htmlspecialchars($error) ?></div>
        <?php endif; ?>

        <?php if ($success !== ''): ?>
            <div class="alert alert-success"><?= htmlspecialchars($success) ?></div>
        <?php endif; ?>

        <form method="post" action="">
            <div class="form-group">
                <label for="nama">Nama</label>
                <input type="text" id="nama" name="nama" value="<?= htmlspecialchars($nama) ?>" required>
            </div>
            <div class="form-group">
                <label for="alamat">Alamat</label>
                <textarea id="alamat" name="alamat" required><?= htmlspecialchars($alamat) ?></textarea>
            </div>
            <div class="form-group">
                <label for="no_hp">No. HP</label>
                <input type="tel" id="no_hp" name="no_hp" value="<?= htmlspecialchars($no_hp) ?>" required>
            </div>
            <div class="form-group">
                <label for="tgl_lahir">Tgl Lahir</label>
                <input type="date" id="tgl_lahir" name="tgl_lahir" value="<?= htmlspecialchars($tgl_lahir) ?>" required>
            </div>
            <div class="form-group">
                <label for="email">Email</label>
                <input type="email" id="email" name="email" value="<?= htmlspecialchars($email) ?>" required>
            </div>
            <button type="submit" class="btn btn-primary btn-full">Simpan</button>
        </form>
    </div>
</body>
</html>
