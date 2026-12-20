@echo off
title University Management System
powershell -ExecutionPolicy Bypass -File "%~dp0build.ps1" -Run
if errorlevel 1 pause
